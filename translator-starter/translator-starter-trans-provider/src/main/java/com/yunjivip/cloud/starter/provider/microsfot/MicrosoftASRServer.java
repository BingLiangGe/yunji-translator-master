package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.microsoft.cognitiveservices.speech.*;
import com.microsoft.cognitiveservices.speech.audio.AudioConfig;
import com.microsoft.cognitiveservices.speech.audio.AudioInputStream;
import com.microsoft.cognitiveservices.speech.audio.AudioStreamFormat;
import com.microsoft.cognitiveservices.speech.audio.PushAudioInputStream;
import com.microsoft.cognitiveservices.speech.transcription.ConversationTranscriber;
import com.microsoft.cognitiveservices.speech.transcription.ConversationTranscriptionEventArgs;
import com.microsoft.cognitiveservices.speech.transcription.ConversationTranscriptionResult;
import com.microsoft.cognitiveservices.speech.util.EventHandlerImpl;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.loadbalance.KeyInfo;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.callback.TransAsrCallback;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.Closeable;
import java.math.BigInteger;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 微软翻译工具类
 */
@Slf4j
@Component
public class MicrosoftASRServer {

    private static final short channels = 1;
    private static final short bitsPerSample = 16;
    private static final long samplesPerSecond = 16000;
    private static final BigInteger timeUnit = BigInteger.valueOf(10_000);

    /**
     * @Author ethon
     * @Description 音频翻译成文本
     * @Date 2023/10/9  4:35 PM
     **/
    public String voiceToTextHttp(String sid, String sourcesLanguage, byte[] audio) {
        KeyInfo keyInfo = MicrosoftProperty.getAsrApiKey();
        try {
            String url = MicrosoftProperty.asrHost + "?language=" + sourcesLanguage;
            String execute = OkUtil.instance(url).method(HttpMethod.POST)
                    .header("Ocp-Apim-Subscription-Key", keyInfo.getKey())
                    .header("Content-Type", "audio/wav; codecs=audio/pcm; samplerate=16000")
                    .body(audio).execute();
            if (StringUtils.isEmpty(execute)) {
                return null;
            }
            JSONObject result = JSON.parseObject(execute);
            return result.getString("DisplayText");
        } catch (Exception e) {
            log.error("音频翻译成文本异常:{}", sid, e);
            return null;
        } finally {
            keyInfo.release();
        }
    }

    @Data(staticConstructor = "create")
    @Accessors(chain = true, fluent = true)
    public static class AsrConfig {
        private boolean debug; // 是否开启微软调试日志
        private Integer initialSilenceTimeoutMs; // 初始静音超时，开始识别前最多等待说话时间
        private Integer segmentationSilenceTimeoutMs; // 分段静音超时, 可以设置为 100 到 5000 之间的整数值，默认500
        private boolean disfluencyRemoval; // 删除不流畅处
        private WsApiCodeEnum action; // ws请求动作
        private String sid; // 请求唯一标识
        private boolean auto; // 开启自动语音识别
        private boolean flow; // 开启流模式返回
        private Integer detectMode; // 识别模式：1单次识别（支持30秒或检测到静音超时）、2连续识别、3角色分离
        private Integer fromLangId; // 源语言id
        private String fromLangCode; // 源语言code
        private Integer toLangId; // 目标语言id
        private String toLangCode; // 目标语言code
        private TransAsrCallback callback; // 识别结果回调处理器

        public AsrConfig from(Integer langId, String langCode) {
            this.fromLangId = langId;
            this.fromLangCode = langCode;
            return this;
        }

        public AsrConfig to(Integer langId, String langCode) {
            this.toLangId = langId;
            this.toLangCode = langCode;
            return this;
        }

        // 是否为持续检测语言
        public boolean isContinuousDetection() {
            return detectMode == 2 || detectMode == 3;
        }
    }

    /**
     * 创建微软ASR对象
     *
     * @param asrConfig asr配置
     */
    public static MicrosoftAsr<?> create(AsrConfig asrConfig) {
        if (asrConfig.detectMode == 3) {// 对话转录
            return new MicrosoftConversationTranscriber(asrConfig);
        } else { // 语音识别
            return new MicrosoftSpeechRecognizer(asrConfig);
        }
    }

    private static MessageInfo getSuccessResult(SpeechRecognitionResult result, long startTime, boolean isLast,
                                                WsApiCodeEnum action, String sid, String asrSid,
                                                Map<String, Integer> langCodeMap) {
        long startMs = (long) (startTime + result.getOffset().divide(timeUnit).doubleValue());
        long endMs = (long) (startMs + result.getDuration().divide(timeUnit).doubleValue());

        MessageInfo messageInfo = MessageInfo.success(sid, asrSid, action, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(),
                result.getText(), CollUtil.getFirst(langCodeMap.values()),
                isLast ? TimeUnit.MILLISECONDS.toSeconds(endMs - startMs) : 0, isLast);
        messageInfo.setDuration(result.getDuration());
        messageInfo.setOffset(result.getOffset());

        Integer from = CollUtil.get(langCodeMap.values(), 0);
        Integer to = ObjectUtil.defaultIfNull(CollUtil.get(langCodeMap.values(), 1), from); // 同一种语言时，to为空使用默认的from
        if (result.getReason() == ResultReason.NoMatch) {
            NoMatchReason noMatchReason = NoMatchDetails.fromResult(result).getReason();
            messageInfo.setLangId(from);
            messageInfo.setTargetLangId(to);
            messageInfo.setNoMatch(Boolean.TRUE);
            log.warn("==> 微软ASR未识别到结果：asrSid: {}, reason: {}, message: {}, from: {}, to: {}", asrSid, noMatchReason,
                    result.getText(), from, to);
            return messageInfo;
        }

        AutoDetectSourceLanguageResult languageResult = AutoDetectSourceLanguageResult.fromResult(result);
        Integer detectLangId = ObjectUtil.defaultIfNull(langCodeMap.get(languageResult.getLanguage()), from); // 检测不到默认用源语言
        if (isLast) {
            // 一句话结束，自动检测源语言兼容处理
            Integer[] languages = MicrosoftCompatibles.autoDetectSourceLanguage(sid, result.getText(), detectLangId, from, to);
            Integer detectFrom = languages[0];
            Integer detectTo = languages[1];
            messageInfo.setLangId(detectFrom);
            messageInfo.setTargetLangId(Objects.equals(detectFrom, detectTo) ? from : detectTo); // 检测语言和目标语言一样，进行反转语言
        } else {
            messageInfo.setLangId(detectLangId);
            messageInfo.setTargetLangId(Objects.equals(detectLangId, to) ? from : to);
        }
        log.info("==> 微软ASR识别：{}, detectLang: {}, asrSid: {}{}, isLast: {}, langMap: {}, message: {}, 最终使用语言: from: {}, to: {}",
                languageResult.getLanguage(), detectLangId, asrSid,
                messageInfo.getSpeakerId() == null ? "" : ", speakerId: " + messageInfo.getSpeakerId(),
                isLast, langCodeMap, result.getText(),
                messageInfo.getLangId(), messageInfo.getTargetLangId());
        return messageInfo;
    }

    /**
     * 微软asr抽象类实现
     */
    public static abstract class MicrosoftAsr<ASR extends Recognizer> implements Closeable {
        final AsrConfig config;
        final String logPrefix;
        final KeyInfo speechKey;
        final ASR recognizer;
        private final PushAudioInputStream audioStream;
        private final AtomicBoolean running = new AtomicBoolean(false);
        private final AtomicBoolean closed = new AtomicBoolean(false);
        private final AtomicBoolean internalClosed = new AtomicBoolean(false);
        private final BlockingQueue<byte[]> audioQueue = new ArrayBlockingQueue<>(5000);
        private final BlockingQueue<Runnable> messageQueue = new ArrayBlockingQueue<>(200);
        private final List<AutoCloseable> closeableList = new LinkedList<>();
        private static final Duration connectTimeout = Duration.ofSeconds(3); // ws连接超时时间
        protected static final Duration waitForStopTimeout = Duration.ofSeconds(10); // 等待识别停止超时时间
        private static final long messageWaitMs = 2000; // 延迟消费消息最大等待间隔毫秒
        private static final long audioBlockWaitMs = 200; // 延迟消费音频流最大等待间隔毫秒
        private static final int maxAudioWaitBlockedTimes = 5 * 180; // 最大扫描到空帧的次数, 3分钟
        private static final ThreadPoolExecutor workerPool = ExecutorBuilder.create()
                .setCorePoolSize(Runtime.getRuntime().availableProcessors() * 2)
                .setMaxPoolSize(500)
                .setKeepAliveTime(60, TimeUnit.SECONDS)
                .setWorkQueue(new LinkedBlockingQueue<>(2000))
                .setThreadFactory(new NamedThreadFactory("microsoft-asr-", false))
                .setHandler(new ThreadPoolExecutor.AbortPolicy())
                .build();

        MicrosoftAsr(AsrConfig config) {
            this.config = config;
            this.speechKey = MicrosoftProperty.getAsrApiKey();
            @SuppressWarnings("unchecked")
            Class<ASR> recognizerClass = (Class<ASR>) ClassUtil.getTypeArgument(getClass());
            this.logPrefix = "=> 微软ASR[" + recognizerClass.getSimpleName() + "]";
            try {
                Map<Integer, String> languageCodeMap = new LinkedHashMap<>();
                languageCodeMap.put(config.fromLangId, config.fromLangCode);
                if (ArrayUtil.isAllNotEmpty(config.toLangId, config.toLangCode)) {
                    languageCodeMap.put(config.toLangId, config.toLangCode);
                }
                Map<Integer, String> langMap = MicrosoftCompatibles.sortLangMap(languageCodeMap);
                // 标记是否反转了语言
                MicrosoftCompatibles.setCacheIfReverseLang(config.sid, languageCodeMap, langMap);
                long initStartMs = System.currentTimeMillis();
                SpeechConfig speechConfig = SpeechConfig.fromSubscription(speechKey.getKey(), MicrosoftProperty.region);
                if (config.debug) {
                    speechConfig.setProperty(PropertyId.Speech_LogFilename, "logs/speech/" + config.sid + ".log"); // 开启日志
                }
                if (config.auto) {
                    if (config.isContinuousDetection()) {
                        speechConfig.setProperty(PropertyId.SpeechServiceConnection_LanguageIdMode, "Continuous"); // 开启持续检测语言
                    }
                } else {
                    // 不开启自动检测语言需要设置这里, 只返回源语言
                    speechConfig.setSpeechRecognitionLanguage(config.fromLangCode);
                }
                if (config.disfluencyRemoval()) {
                    speechConfig.setProperty(PropertyId.SpeechServiceResponse_PostProcessingOption, "TrueText"); // 删除不流畅之处
                }
                if (config.initialSilenceTimeoutMs() != null) {
                    // 初始静默超时值
                    speechConfig.setProperty(PropertyId.SpeechServiceConnection_InitialSilenceTimeoutMs, config.initialSilenceTimeoutMs() + "");
                }
                if (config.segmentationSilenceTimeoutMs() != null) {
                    // 分段静音超时, 取值区间 [100, 5000], 默认：500
                    speechConfig.setProperty(PropertyId.Speech_SegmentationSilenceTimeoutMs, config.segmentationSilenceTimeoutMs() + "");
                }
                // 其他配置设置
                initialize(speechConfig);
                AudioStreamFormat waveFormatPCM = AudioStreamFormat.getWaveFormatPCM(samplesPerSecond, bitsPerSample, channels);
                this.audioStream = AudioInputStream.createPushStream(waveFormatPCM);
                AudioConfig audioConfig = AudioConfig.fromStreamInput(audioStream);
                if (config.auto) { // 自动语言检测
                    AutoDetectSourceLanguageConfig autoDetectSourceLanguageConfig =
                            AutoDetectSourceLanguageConfig.fromLanguages(ListUtil.toList(langMap.values()));
                    closeableList.add(autoDetectSourceLanguageConfig);
                    this.recognizer = ReflectUtil.newInstance(recognizerClass, speechConfig, autoDetectSourceLanguageConfig, audioConfig);
                } else {
                    this.recognizer = ReflectUtil.newInstance(recognizerClass, speechConfig, audioConfig);
                }
                // 需要关闭释放的底层资源
                closeableList.addAll(Arrays.asList(audioStream, recognizer, speechConfig, audioConfig, waveFormatPCM::close));
                // 启动监听
                workerPool.execute(() -> startAsyncListening(initStartMs, langMap));
            } catch (Exception e) {
                log.error("{}初始化失败", logPrefix, e);
                speechKey.release();
                throw e;
            }
        }

        /**
         * 开始异步监听
         */
        private void startAsyncListening(long initStartMs, Map<Integer, String> languageCodeMap) {
            Map<String, Integer> langCodeMap = MapUtil.inverse(languageCodeMap);
            AtomicReference<String> asrSidRef = new AtomicReference<>(SnowFlake.nextStrId());
            CountDownLatch startedLatch = new CountDownLatch(1);
            AtomicLong startTime = new AtomicLong();
            AsrConfig config = this.config;
            TransAsrCallback callback = config.callback;

            recognizer.sessionStarted.addEventListener((s, e) -> {
                if (running.compareAndSet(false, true)) {
                    startedLatch.countDown(); // 通知队列写入消费
                }
                startTime.set(System.currentTimeMillis());
                log.info("{}开始监听。。。。。。。sid: {}, sessionId: {}, 识别模式：{}, 初始化耗时: {} ms", logPrefix, config.sid,
                        e.getSessionId(), config.detectMode == 1 ? "单次" : "连续", System.currentTimeMillis() - initStartMs);
            });
            recognizer.sessionStopped.addEventListener((s, e) -> {
                running.compareAndSet(true, false);
                log.info("{}-sessionStopped, sid:{}, sessionId: {}", logPrefix, config.sid, e.getSessionId());
                MessageInfo messageInfo = MessageInfo.fail(config.sid, config.action, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.SERVER_DISCONNECT);
                messageInfo.setCauseBySessionStopped(Boolean.TRUE);
                messageQueue.add(() -> callback.callback(config.action, messageInfo));
            });
            if (config.flow) { // 开启流式响应，返回识别中间结果
                recognizingHandler().addEventListener((s, e) -> {
                    try (SpeechRecognitionResult result = getResult(e)) {
                        if (StrUtil.isNotBlank(result.getText())) {
                            MessageInfo messageInfo = handleResult(result, getSuccessResult(result, startTime.get(), false, config.action, config.sid, asrSidRef.get(), langCodeMap));
                            messageQueue.add(() -> callback.callback(config.action, messageInfo));
                        }
                    }
                });
            }
            recognizedHandler().addEventListener((s, e) -> {
                try (SpeechRecognitionResult result = getResult(e)) {
                    String asrSid = asrSidRef.getAndSet(SnowFlake.nextStrId());
                    if ((result.getReason() == ResultReason.RecognizedSpeech && StrUtil.isNotBlank(result.getText()))
                            || (result.getReason() == ResultReason.NoMatch || StrUtil.isBlank(result.getText()))) {
                        MessageInfo messageInfo = handleResult(result, getSuccessResult(result, startTime.get(), true, config.action, config.sid, asrSid, langCodeMap));
                        messageQueue.add(() -> callback.callback(config.action, messageInfo));
                    } else {
                        log.error("{}-recognized error, sid: {}, asrSid: {}, reason: {}", logPrefix, config.sid, asrSid, result.getReason());
                    }
                }
            });
            canceledHandler().addEventListener((s, e) -> {
                running.set(false);
                try (SpeechRecognitionResult result = getResult(e)) {
                    CancellationDetails cancellationDetails = CancellationDetails.fromResult(result);
                    log.warn("{}-canceled, sid:{}, sessionId: {}, {}", logPrefix, config.sid, e.getSessionId(), cancellationDetails);
                    MessageInfo messageInfo = MessageInfo.fail(config.sid, config.action, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.SERVER_DISCONNECT);
                    messageQueue.add(() -> callback.callback(config.action, messageInfo));
                }
            });
            try {
                internalStart();
                // 等待连接建立，超时退出关闭释放资源
                if (startedLatch.await(connectTimeout.toMillis(), TimeUnit.MILLISECONDS)) {
                    // 消费识别消息结果
                    ThreadUtil.execAsync(this::readMessageQueueData);
                    // 消费写入音频数据
                    writeAudioQueueData();
                } else {
                    log.info("{}建立连接超时断开。sid: {}", logPrefix, config.sid);
                }
                log.info("{}监听退出。sid: {}", logPrefix, config.sid);
            } catch (Exception e) {
                running.set(false);
                log.error("{}监听异常, sid: {}", logPrefix, config.sid, e);
            } finally {
                close();
            }
        }

        private SpeechRecognitionResult getResult(RecognitionEventArgs e) {
            if (e instanceof SpeechRecognitionEventArgs) return ((SpeechRecognitionEventArgs) e).getResult();
            if (e instanceof ConversationTranscriptionEventArgs)
                return ((ConversationTranscriptionEventArgs) e).getResult();
            throw new IllegalStateException("invalid recognition event");
        }

        @SuppressWarnings("all")
        public final void write(byte[] audio) {
            if (audio != null && audio.length > 0) {
                try {
                    audioQueue.put(audio);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        // PushAudioInputStream 的 write 方法会进入一个enterUseObject进行 inUseCount 判断
        // 达到100次。线程会锁住。导致无法创建ASR实例; 这里保证在单线程中循环读取队列数据写入，避免线程竞争达到100次
        @SuppressWarnings("all")
        private void writeAudioQueueData() {
            log.info("{}开始消费音频流队列数据。。。当前 size: {}, sid: {}", logPrefix, audioQueue.size(), config.sid);
            AtomicBoolean running = this.running;
            BlockingQueue<byte[]> audioQueue = this.audioQueue;
            PushAudioInputStream stream = this.audioStream;
            int waitBlockedTimes = 0;
            try {
                // 一定次数内未接收到数据, 退出循环
                while (running.get() && waitBlockedTimes < maxAudioWaitBlockedTimes) {
                    // 通过阻塞队列等待指定延迟内获取数据, 避免CPU空转导致升高
                    byte[] bytes = audioQueue.poll(audioBlockWaitMs, TimeUnit.MILLISECONDS);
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
                log.info("{}音频流消费退出. sid: {}, running: {}, waitBlockedTimes: {}", logPrefix, config.sid, running.get(), waitBlockedTimes);
            }
        }

        private void readMessageQueueData() {
            log.info("{}开始消费消息队列数据。。。当前 size: {}, sid: {}", logPrefix, messageQueue.size(), config.sid);
            AtomicBoolean internalClosed = this.internalClosed;
            BlockingQueue<Runnable> messageQueue = this.messageQueue;
            try {
                while (!internalClosed.get() || !messageQueue.isEmpty()) {
                    // 通过阻塞队列等待指定延迟内获取数据, 避免CPU空转导致升高
                    Runnable runnable = messageQueue.poll(messageWaitMs, TimeUnit.MILLISECONDS);
                    if (runnable != null) {
                        try {
                            runnable.run();
                        } catch (Exception e) {
                            log.error("{}消息消费异常, sid: {}", logPrefix, config.sid, e);
                        }
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                log.info("{}消息消费退出, sid: {}, running: {}, messageQueueSize: {}", logPrefix, config.sid, running.get(), messageQueue.size());
            }
        }

        @Override
        public void close() {
            if (closed.compareAndSet(false, true)) {
                try {
                    try {
                        internalClose();
                    } catch (Throwable e) {
                        log.error("{}停止监听异常, sid: {}。。。。。。。", logPrefix, config.sid, e);
                    }
                    internalClosed.set(true); // 内部停止结束
                    speechKey.release(); // 释放语音服务key

                    for (AutoCloseable closeable : closeableList) {
                        try {
                            closeable.close();
                        } catch (Throwable e) {
                            log.error("{}回收资源异常。。。。。。。sid: {}", logPrefix, config.sid, e);
                        }
                    }
                } finally {
                    audioQueue.clear();
                    MicrosoftCompatibles.removeReverseLangCache(config.sid);
                }
                log.info("{}回收资源。。。结束, sid: {}", logPrefix, config.sid);
            }
        }

        // @formatter:off
        void initialize(SpeechConfig speechConfig) {}
        abstract EventHandlerImpl<? extends RecognitionEventArgs> recognizingHandler();
        abstract EventHandlerImpl<? extends RecognitionEventArgs> recognizedHandler();
        abstract EventHandlerImpl<? extends RecognitionEventArgs> canceledHandler();
        abstract void internalStart() throws Exception;
        abstract void internalClose() throws Exception;
        MessageInfo handleResult(SpeechRecognitionResult result, MessageInfo messageInfo) { return messageInfo; }
        // @formatter:on
    }

    /**
     * 语音识别器
     */
    private static class MicrosoftSpeechRecognizer extends MicrosoftAsr<SpeechRecognizer> {
        volatile Future<?> recognizeOnceFuture; // 单次识别的Future

        MicrosoftSpeechRecognizer(AsrConfig config) {
            super(config);
        }

        // @formatter:off
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> recognizingHandler() { return recognizer.recognizing; }
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> recognizedHandler() { return recognizer.recognized; }
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> canceledHandler() { return recognizer.canceled; }
        // @formatter:on

        @Override
        void internalStart() throws Exception {
            if (Objects.equals(config.detectMode, 1)) {
                this.recognizeOnceFuture = recognizer.recognizeOnceAsync(); // 开启单次识别，支持30秒内音频识别
            } else if (Objects.equals(config.detectMode, 2)) {
                recognizer.startContinuousRecognitionAsync().get(); // 开启持续识别
            }
        }

        @Override
        void internalClose() throws Exception {
            if (config.isContinuousDetection()) {
                recognizer.stopContinuousRecognitionAsync().get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
            } else {
                if (recognizeOnceFuture != null) {
                    recognizeOnceFuture.get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
                }
            }
        }
    }

    /**
     * 对话转录器
     */
    private static class MicrosoftConversationTranscriber extends MicrosoftAsr<ConversationTranscriber> {

        MicrosoftConversationTranscriber(AsrConfig config) {
            super(config);
        }

        @Override
        void initialize(SpeechConfig speechConfig) {
            // 开启中间结果包含说话者标识（此配置开启会导致结果不连续，断句错误）
//            speechConfig.setProperty(PropertyId.SpeechServiceResponse_DiarizeIntermediateResults, "true");
        }

        // @formatter:off
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> recognizingHandler() { return recognizer.transcribing; }
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> recognizedHandler() { return recognizer.transcribed; }
        @Override
        EventHandlerImpl<? extends RecognitionEventArgs> canceledHandler() { return recognizer.canceled; }
        // @formatter:on

        @Override
        void internalStart() throws Exception {
            recognizer.startTranscribingAsync().get(); // 开启转录
        }

        @Override
        void internalClose() throws Exception {
            recognizer.stopTranscribingAsync().get(waitForStopTimeout.toMillis(), TimeUnit.MILLISECONDS);
        }

        @Override
        MessageInfo handleResult(SpeechRecognitionResult result, MessageInfo messageInfo) {
            messageInfo.setSpeakerId(((ConversationTranscriptionResult) result).getSpeakerId());
            return messageInfo;
        }
    }
}
