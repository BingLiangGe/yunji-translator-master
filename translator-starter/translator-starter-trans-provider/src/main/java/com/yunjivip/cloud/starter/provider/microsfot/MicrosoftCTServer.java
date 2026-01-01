package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import com.microsoft.cognitiveservices.speech.audio.AudioInputStream;
import com.microsoft.cognitiveservices.speech.audio.AudioStreamFormat;
import com.microsoft.cognitiveservices.speech.audio.PushAudioInputStream;
import com.microsoft.cognitiveservices.speech.transcription.*;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.loadbalance.KeyInfo;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.basic.ct.ConversationApi;
import com.yunjivip.cloud.starter.provider.basic.ct.CtMessage;
import com.yunjivip.cloud.starter.provider.callback.TransCTCallback;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Closeable;
import java.io.IOException;
import java.math.BigInteger;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 微软对话翻译
 * <p>
 * Created by mike on 2025/04/20
 */
@Slf4j
public class MicrosoftCTServer implements Closeable {

    @Data(staticConstructor = "create")
    @Accessors(chain = true, fluent = true)
    public static class CtConfig {
        private boolean debug; // 是否开启微软调试日志
        private WsApiCodeEnum action = WsApiCodeEnum.CT; // ws请求动作
        private String sid; // 请求唯一标识
        private Integer fromLangId; // 源语言id
        private String fromLangCode; // 源语言code
        private Map<Integer, String> asrLangMap; // asr语言id -> code集合
        private String conversationId; // 对话id
        private boolean creator; // 是否为创建者
        private String nickname; // 昵称
        private TransCTCallback callback; // 结果回调处理器
    }

    private static final short channels = 1;
    private static final short bitsPerSample = 16;
    private static final long samplesPerSecond = 16000;
    private static final BigInteger timeUnit = BigInteger.valueOf(10_000);
    private static final String logPrefix = "=> 微软CT";
    @Getter
    private ConversationApi conversationApi;
    private final KeyInfo speechKey;
    private final CtConfig config;
    private final PushAudioInputStream audioStream;
    private final ConversationTranslator translator;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private final AtomicBoolean closed = new AtomicBoolean(false);
    private final AtomicBoolean leaved = new AtomicBoolean(false);
    private final BlockingQueue<byte[]> queue = new ArrayBlockingQueue<>(5000);
    private final List<AutoCloseable> closeableList = new LinkedList<>();
    private static final Duration connectTimeout = Duration.ofSeconds(3); // ws连接超时时间
    protected static final Duration waitForStopTimeout = Duration.ofSeconds(10); // 等待识别停止超时时间
    private static final long blockWaitMs = 200; // 延迟消费最大等待间隔毫秒
    private static final int maxWaitBlockedTimes = 5 * 180; // 最大扫描到空帧的次数, 3分钟
    private static final ThreadPoolExecutor workerPool = ExecutorBuilder.create()
            .setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2)
            .setMaxPoolSize(500)
            .setKeepAliveTime(60, TimeUnit.SECONDS)
            .setWorkQueue(new LinkedBlockingQueue<>(2000))
            .setThreadFactory(new NamedThreadFactory("microsoft-ct-", false))
            .setHandler(new ThreadPoolExecutor.AbortPolicy())
            .build();

    public MicrosoftCTServer(CtConfig config) {
        this.config = config;
        this.speechKey = MicrosoftProperty.getAsrApiKey();
        long initStartMs = System.currentTimeMillis();

        SpeechConfig speechConfig = SpeechConfig.fromSubscription(speechKey.getKey(), MicrosoftProperty.region);
        if (config.debug) {
            speechConfig.setProperty(PropertyId.Speech_LogFilename, "logs/speech/" + config.sid + ".log"); // 开启日志
        }
        speechConfig.setSpeechRecognitionLanguage(config.fromLangCode());
        speechConfig.setProperty(PropertyId.SpeechServiceConnection_LanguageIdMode, "Continuous"); // 开启持续检测语言
        if (config.creator()) {
            try {
                // 创建对话
                this.conversationApi = new MicrosoftConversation(Conversation.createConversationAsync(speechConfig, config.conversationId())
                        .get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS));
                // 开始对话
                this.conversationApi.startConversation();
            } catch (Exception e) {
                throw new RuntimeException("Create conversation failed", e);
            }
        }
        AudioStreamFormat waveFormatPCM = AudioStreamFormat.getWaveFormatPCM(samplesPerSecond, bitsPerSample, channels);
        this.audioStream = AudioInputStream.createPushStream(waveFormatPCM);
        AudioConfig audioConfig = AudioConfig.fromStreamInput(audioStream);
        this.translator = new ConversationTranslator(audioConfig);
        // 需要关闭释放的底层资源
        closeableList.addAll(Arrays.asList(audioStream, translator, conversationApi, speechConfig, audioConfig, waveFormatPCM::close));
        // 启动监听
        workerPool.execute(() -> startAsyncListening(initStartMs));
    }

    private void startAsyncListening(long initStartMs) {
        AtomicReference<String> asrSidRef = new AtomicReference<>(SnowFlake.nextStrId());
        CountDownLatch startedLatch = new CountDownLatch(1);
        AtomicLong startTime = new AtomicLong();
        TransCTCallback callback = config.callback();
        Map<String, Integer> langMap = MapUtil.inverse(config.asrLangMap());

        translator.sessionStarted.addEventListener((s, e) -> {
            if (running.compareAndSet(false, true)) {
                startedLatch.countDown(); // 通知队列写入消费
            }
            startTime.set(System.currentTimeMillis());
            log.info("{}开始监听。。。。。。。sid: {}, sessionId: {}, 初始化耗时: {} ms", logPrefix, config.sid,
                    e.getSessionId(), System.currentTimeMillis() - initStartMs);
        });
        translator.sessionStopped.addEventListener((s, e) -> {
            running.compareAndSet(true, false);
            log.info("{}-sessionStopped, sid:{}, sessionId: {}", logPrefix, config.sid, e.getSessionId());
            MessageInfo messageInfo = MessageInfo.fail(config.sid, config.action, TranslationModeEnum.CT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.SERVER_DISCONNECT);
            messageInfo.setCauseBySessionStopped(Boolean.TRUE);
            callback.callback(config.action, messageInfo);
        });
        translator.canceled.addEventListener((s, e) -> {
            running.set(false);
            try (ConversationTranslationResult result = e.getResult()) {
                CancellationDetails cancellationDetails = CancellationDetails.fromResult(result);
                log.warn("{}-canceled, sid:{}, sessionId: {}, {}", logPrefix, config.sid, e.getSessionId(), cancellationDetails);
                callback.callback(config.action, MessageInfo.fail(config.sid, config.action, TranslationModeEnum.CT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.SERVER_DISCONNECT));
            }
        });
        translator.transcribing.addEventListener((s, e) -> {
            try (ConversationTranslationResult result = e.getResult()) {
                if (StrUtil.isNotBlank(result.getText())) {
                    callback.callback(config.action, getSuccessResult(result, CtMessage.MessageType.transcribing, startTime.get(), asrSidRef.get(), langMap));
                }
            }
        });
        translator.transcribed.addEventListener((s, e) -> {
            try (ConversationTranslationResult result = e.getResult()) {
                if (result.getReason() == ResultReason.TranslatedSpeech && StrUtil.isNotBlank(result.getText())) {
                    String asrSid = asrSidRef.getAndSet(SnowFlake.nextStrId());
                    callback.callback(config.action, getSuccessResult(result, CtMessage.MessageType.transcribed, startTime.get(), asrSid, langMap));
                } else if (result.getReason() == ResultReason.NoMatch || StrUtil.isBlank(result.getText())) {
                    String asrSid = asrSidRef.getAndSet(SnowFlake.nextStrId());
                    callback.callback(config.action, getSuccessResult(result, CtMessage.MessageType.transcribed, startTime.get(), asrSid, langMap));
                }
            }
        });
        translator.textMessageReceived.addEventListener((s, e) -> {
            try (ConversationTranslationResult result = e.getResult()) {
                if (StrUtil.isNotBlank(result.getText())) {
                    callback.callback(config.action, getSuccessResult(result, CtMessage.MessageType.textMessage, startTime.get(), asrSidRef.get(), langMap));
                }
            }
        });
        translator.participantsChanged.addEventListener((s, e) -> {
            callback.callback(config.action, getSuccessResult(e));
        });
        translator.conversationExpiration.addEventListener((s, e) -> {
            log.info("sessionId: {}, expirationTime: {}", e.getSessionId(), DateTime.of(e.getExpirationTime()));
        });
        try {
            try {
                System.err.println("conversationId = " + conversationApi.getConversationId());
                // 加入对话
                translator.joinConversationAsync(conversationApi.getConversationId(), config.nickname(), config.fromLangCode())
                        .get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
            } catch (Exception e) {
                throw new RuntimeException("Join conversation failed", e);
            }
            // 开始转录
            translator.startTranscribingAsync();
            // 等待连接建立，超时退出关闭释放资源
            if (startedLatch.await(connectTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                writeQueueData();
            } else {
                log.info("{}建立连接超时断开：{}", logPrefix, config.sid);
            }
            log.info("{}监听退出：{}", logPrefix, config.sid);
        } catch (Exception e) {
            running.set(false);
            log.error("{}监听异常, sid: {}", logPrefix, config.sid, e);
        } finally {
            close();
        }
    }

    @Override
    public void close() {
        if (closed.compareAndSet(false, true)) {
            try {
                try {
                    if (!leaved.get()) {
                        translator.leaveConversationAsync().get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
                    }
                    translator.stopTranscribingAsync().get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
                } catch (Throwable e) {
                    log.error("{}停止监听异常, sid: {}。。。。。。。", logPrefix, config.sid, e);
                } finally {
                    speechKey.release();
                }
                for (AutoCloseable closeable : closeableList) {
                    try {
                        closeable.close();
                    } catch (Throwable e) {
                        log.error("{}回收资源异常。。。。。。。", logPrefix, e);
                    }
                }
            } finally {
                queue.clear();
            }
            log.info("{}回收资源。。。结束", logPrefix);
        }
    }

    private MessageInfo getSuccessResult(ConversationTranslationResult result, CtMessage.MessageType type, long startTime,
                                         String asrSid, Map<String, Integer> langMap) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setSuccess(true);
        messageInfo.setNewDictionary(false);
        messageInfo.setSid(config.sid());
        messageInfo.setAsrSid(asrSid);
        messageInfo.setMode(TranslationModeEnum.CT.name());
        messageInfo.setChannelCode(TranslatorNameEnum.MICROSOFT.name());
        messageInfo.setAction(config.action().name());
        messageInfo.setLast(type == CtMessage.MessageType.transcribed);
        long startMs = (long) (startTime + result.getOffset().divide(timeUnit).doubleValue());
        long endMs = (long) (startMs + result.getDuration().divide(timeUnit).doubleValue());
        messageInfo.setTime(type == CtMessage.MessageType.transcribed ? TimeUnit.MILLISECONDS.toSeconds(endMs - startMs) : 0);

        if (result.getReason() == ResultReason.NoMatch) {
            NoMatchReason noMatchReason = NoMatchDetails.fromResult(result).getReason();
            messageInfo.setNoMatch(Boolean.TRUE);
            log.warn("{}未识别到结果：asrSid: {}, reason: {}", logPrefix, asrSid, noMatchReason);
            return messageInfo;
        }
        Map<Integer, String> translationsMap = new HashMap<>();
        Map<String, String> translations = result.getTranslations();
        if (MapUtil.isNotEmpty(translations)) {
            translations.forEach((langCode, translationText) -> {
                Integer langId = langMap.get(langCode);
                if (langId != null) {
                    translationsMap.put(langId, translationText);
                }
            });
        }
        Integer langId = langMap.get(result.getOriginalLang());
        CtMessage ctMessage = CtMessage.create()
                .setMessageType(type)
                .setContent(result.getText())
                .setLangId(langId)
                .setLangCode(result.getOriginalLang())
                .setDuration(result.getDuration())
                .setOffset(result.getOffset())
                .setUser(parseUser(result.getParticipantId()))
                .setTranslations(translationsMap);
        messageInfo.setObjectData(ctMessage);
        log.info("{}：转录回调, asrSid: {}, isLast: {}, CtMessage: {}", logPrefix, asrSid, messageInfo.isLast(), ctMessage);
        return messageInfo;
    }

    private MessageInfo getSuccessResult(ConversationParticipantsChangedEventArgs eventArgs) {
        ParticipantChangedReason reason = eventArgs.getReason();
        List<CtMessage.User> userList = eventArgs.getParticipants().stream()
                .map(this::parseUser).collect(Collectors.toList());
        CtMessage.UserChangedType userChangedType = null;
        if (reason == ParticipantChangedReason.JoinedConversation) {
            userChangedType = CtMessage.UserChangedType.joined;
        } else if (reason == ParticipantChangedReason.LeftConversation) {
            userChangedType = CtMessage.UserChangedType.leaved;
        } else if (reason == ParticipantChangedReason.Updated) {
            userChangedType = CtMessage.UserChangedType.updated;
        }
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setSuccess(true);
        messageInfo.setNewDictionary(false);
        messageInfo.setSid(config.sid());
        messageInfo.setAction(config.action().name());
        messageInfo.setMode(TranslationModeEnum.CT.name());
        messageInfo.setChannelCode(TranslatorNameEnum.MICROSOFT.name());
        messageInfo.setObjectData(CtMessage.create()
                .setMessageType(CtMessage.MessageType.userChanged)
                .setUserChangedType(userChangedType)
                .setUserList(userList));
        log.info("{}用户变更, {}", logPrefix, JSON.toJSONString(messageInfo.getObjectData()));
        return messageInfo;
    }

    private CtMessage.User parseUser(Participant participant) {
        try (Participant user = participant) {
            return CtMessage.User.create()
                    .setUserId(user.getId())
                    .setNickname(user.getDisplayName())
                    .setAvatar(user.getAvatar())
                    .setIsHost(user.isHost())
                    .setIsMuted(user.isMuted())
                    .setIsUsingTts(user.isUsingTts());
        }
    }

    private CtMessage.User parseUser(String participantId) {
        return parseUser(Participant.from(participantId));
    }

    @SuppressWarnings("all")
    public final void write(byte[] audio) {
        if (audio != null && audio.length > 0) {
            try {
                queue.put(audio);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // PushAudioInputStream 的 write 方法会进入一个enterUseObject进行 inUseCount 判断
    // 达到100次。线程会锁住。导致无法创建ASR实例; 这里保证在单线程中循环读取队列数据写入，避免线程竞争达到100次
    @SuppressWarnings("all")
    private void writeQueueData() {
        log.info("{}开始消费队列数据。。。当前 size: {}", logPrefix, queue.size());
        BlockingQueue<byte[]> dataQueue = this.queue;
        PushAudioInputStream stream = this.audioStream;
        int waitBlockedTimes = 0;
        try {
            // 一定次数内未接收到数据, 退出循环
            while (running.get() && waitBlockedTimes < maxWaitBlockedTimes) {
                // 通过阻塞队列等待指定延迟内获取数据, 避免CPU空转导致升高
                byte[] bytes = dataQueue.poll(blockWaitMs, TimeUnit.MILLISECONDS);
                if (bytes != null) {
                    waitBlockedTimes = 0; // 重置统计次数
                    stream.write(bytes);
                } else {
                    waitBlockedTimes++;
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            running.set(false);
        } finally {
            log.info("{}消费退出, running: {}, waitBlockedTimes: {}", logPrefix, running.get(), waitBlockedTimes);
        }
    }

    public void sendMessage(String message) {
        translator.sendTextMessageAsync(message);
    }

    @RequiredArgsConstructor
    public class MicrosoftConversation implements ConversationApi {
        private final Conversation conversation;

        @Override
        public void close() throws IOException {
            conversation.close();
        }

        @Override
        public void lockConversation() {
            conversation.lockConversationAsync();
        }

        @Override
        public void unlockConversation() {
            conversation.unlockConversationAsync();
        }

        @Override
        public String getConversationId() {
            return conversation.getConversationId();
        }

        @Override
        public void startConversation() {
            conversation.startConversationAsync();
        }

        @Override
        public void leaveConversation() {
            if (leaved.compareAndSet(false, true)) {
                translator.leaveConversationAsync();
            }
        }

        @Override
        public void endConversation() {
            try {
                conversation.endConversationAsync();
            } finally {
                conversation.deleteConversationAsync();
            }
        }

        @Override
        public void addUser(String userId, Integer langId, String voiceSignature) {
            conversation.addParticipantAsync(Participant.from(userId, config.asrLangMap().get(langId), voiceSignature));
        }

        @Override
        public void removeUser(String userId) {
            conversation.removeParticipantAsync(userId);
        }

        @Override
        public void muteUser(String userId) {
            conversation.muteParticipantAsync(userId);
        }

        @Override
        public void unmuteUser(String userId) {
            conversation.unmuteParticipantAsync(userId);
        }

        @Override
        public void muteAllUser() {
            conversation.muteAllParticipantsAsync();
        }

        @Override
        public void unmuteAllUser() {
            conversation.unmuteAllParticipantsAsync();
        }

        @Override
        public void sendTextMessage(String message) {
            translator.sendTextMessageAsync(message);
        }
    }
}
