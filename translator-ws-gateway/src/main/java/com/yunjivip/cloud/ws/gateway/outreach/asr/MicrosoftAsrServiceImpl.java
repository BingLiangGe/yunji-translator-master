package com.yunjivip.cloud.ws.gateway.outreach.asr;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.*;
import com.yunjivip.cloud.core.constants.DeviceConfigs;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.starter.provider.basic.FrameAccumulator;
import com.yunjivip.cloud.starter.provider.callback.TransAsrCallback;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer.AsrConfig;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer.MicrosoftAsr;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MicrosoftAsrServiceImpl implements AsrService, TransAsrCallback {
    private final LoadingCache<String, MicrosoftAsr<?>> asrInstanceCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .removalListener(this::closeSever)
            .build(new CacheLoader<String, MicrosoftAsr<?>>() {
                @Override
                public MicrosoftAsr<?> load(@NotNull String key) {
                    return null;
                }
            });
    private final LoadingCache<String, MicrosoftAsr<?>> asrActiveCheckerCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS) // 3分钟没有消息接收自动清理资源
            .removalListener(new RemovalListener<String, MicrosoftAsr<?>>() {
                @Override
                public void onRemoval(@NotNull RemovalNotification<String, MicrosoftAsr<?>> notification) {
                    if (notification.getCause() == RemovalCause.EXPIRED) {
                        try {
                            String sid = notification.getKey();
                            BaseRequest request = sessionCache.getRequestBySid(sid);
                            if (request == null) {
                                asrInstanceCache.invalidate(sid);
                                return;
                            }
                            WsApiCodeEnum codeEnum = WsApiCodeEnum.getAction(request.getAction());
                            request.getAttributes().putIfAbsent(DISCONNECT, Boolean.FALSE); // 用于过期断开连接标识

                            asrInstanceCache.invalidate(sid);
                            // 一段时间内没收到识别信息，发送断开连接消息
                            callback(codeEnum, MessageInfo.fail(sid, codeEnum, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.SERVER_DISCONNECT));
                        } finally {
                            closeSever(notification); // 关闭微软ASR连接
                        }
                    }
                }
            }).build(new CacheLoader<String, MicrosoftAsr<?>>() {
                @Override
                public MicrosoftAsr<?> load(@NotNull String key) {
                    return null;
                }
            });
    private static final String DISCONNECT = "disconnect";
    {
        ScheduledExecutorService cleanUpInActiveExecutor = Executors.newSingleThreadScheduledExecutor();
        cleanUpInActiveExecutor.scheduleAtFixedRate(asrActiveCheckerCache::cleanUp, 1, 1, TimeUnit.SECONDS);
        Runtime.getRuntime().addShutdownHook(new Thread(cleanUpInActiveExecutor::shutdown));
    }
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private AsrContext asrContext;
    @Autowired
    private MicrosoftASRServer microsoftASRServer;
    @Autowired
    private FrameAccumulator frameAccumulator;// 数据攒帧器
    @Autowired
    private MicrosoftConfig microsoftConfig;

    /**
     * @Author yang
     * @Description 微软ASR服务(需转码)
     * 这种方式虽然也能实时返回客户端数据，但是效率没有上面不断推送音频流的高，但是两种方式都可以使用
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        log.info("微软ASR服务,[ASR],action:{},sid:{},channelVo:{}", action, sid, JSON.toJSONString(vo));
        boolean flow = Objects.equals(vo.getFlow(), 1); // 是否使用流式返回：0不开启, 1开启
        boolean auto = Objects.equals(vo.getAuto(), 1); // 是否开启自动语言检测：0不开启, 1开启
        Integer detectMode = ObjectUtil.defaultIfNull(vo.getDetectMode(), 1); // ASR识别模式：1单次识别 2连续识别

        boolean isOld = action == WsApiCodeEnum.ATS || action == WsApiCodeEnum.ASR;
        BaseRequest request = sessionCache.getRequestBySid(sid);
        Optional.ofNullable(request).ifPresent(r -> r.setFlag(flag.name()));
        MicrosoftConfig.Asr asr = microsoftConfig.getAsr();

        if (FlagEnum.START.equals(flag)) {
            if (isOld) {
                asrContext.init(sid);
                return;
            }
            AsrExtraParams extraParams = vo.getExtraParams();
            // 初始静音超时，开始识别前最多等待说话时间
            Integer initialSilenceTimeoutMs = extraParams.getInitialSilenceTimeoutMs();
            // 静音分段超时/毫秒
            Integer segmentationSilenceTimeoutMs = extraParams.getSegmentationSilenceTimeoutMs();
            JSONObject deviceConfig = sessionCache.getDeviceConfig(sid);
            if (segmentationSilenceTimeoutMs == null) {
                segmentationSilenceTimeoutMs = DeviceConfigs.get(deviceConfig, DeviceConfigs.microsoft_asr_segmentationSilenceTimeoutMs, Integer.class);
            }
            // 微软ASR识别 删除不流畅之处
            Boolean disfluencyRemoval = DeviceConfigs.get(deviceConfig, DeviceConfigs.microsoft_asr_disfluencyRemoval, Boolean.class, false);
            AsrConfig asrConfig = AsrConfig.create().callback(this)
                    .action(action).debug(asr.isDebug())
                    .initialSilenceTimeoutMs(initialSilenceTimeoutMs)
                    .segmentationSilenceTimeoutMs(segmentationSilenceTimeoutMs)
                    .disfluencyRemoval(disfluencyRemoval)
                    .sid(sid).auto(auto).flow(flow).detectMode(detectMode)
                    .from(vo.getFrom().getLangId(), vo.getFrom().getLanguageCode())
                    .to(vo.getTo().getLangId(), vo.getTo().getLanguageCode());

            MicrosoftAsr<?> microsoftAsr = MicrosoftASRServer.create(asrConfig);
            asrInstanceCache.put(sid, microsoftAsr);
            asrActiveCheckerCache.put(sid, microsoftAsr);
            if (asr.isFrameEnabled()) {
                // 添加攒帧配置
                FrameAccumulator.Config config = FrameAccumulator.Config.create()
                        .frameSize(asr.getFrameSize()).build();
                frameAccumulator.addConfig(sid, config, microsoftAsr::write);
            }
        } else if (FlagEnum.END.equals(flag)) {
            if (isOld) {
                byte[] audio = asrContext.getAudio(sid);
                try {
                    if (ArrayUtil.isEmpty(audio)) {
                        return;
                    }
                    String result = microsoftASRServer.voiceToTextHttp(sid, vo.getFrom().getLanguageCode(), audio);
                    log.info("微软ASR服务回调,sid:{},result:{},vo:{}", sid, result, JSON.toJSONString(vo));
                    if (StringUtils.isBlank(result)) {
                        messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
                    } else {
                        MessageInfo messageInfo = MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT.name(), vo.getFromLangId(), System.currentTimeMillis(), result);
//                        if (auto) {
//                            Integer[] languages = MicrosoftCompatibles.autoDetectSourceLanguage(result, vo.getFromLangId(), vo.getToLangIdOrElseFromId());
//                            messageInfo.setLangId(languages[0]);
//                            messageInfo.setTargetLangId(languages[1]);
//                        }
                        messageConsumer.consumer(messageInfo);
                    }
                    //byte[] convertAudio = AudioConvertUtil.INSTANCE.formatConvert(audio, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.WAV, AudioRateEnum.RATE_16000);
                } catch (Exception e) {
                    log.error("微软ASR服务异常1,[ASR],action:{},sid:{},异常:{}", action, sid, e);
                } finally {
                    asrContext.invalidate(sid);
                }
            } else {
                asrInstanceCache.invalidate(sid);
                asrActiveCheckerCache.invalidate(sid);
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        MicrosoftAsr<?> server = asrInstanceCache.getIfPresent(sid);
        if (server != null) {
            // 流式ASR走此逻辑
            if (microsoftConfig.getAsr().isFrameEnabled()) {
                frameAccumulator.addFrame(sid, bytes);
            } else {
                server.write( bytes);
            }
        } else {
            asrContext.add(sid, bytes);
        }
    }

    @Override
    public String callback(WsApiCodeEnum action, MessageInfo messageInfo) {
        asrActiveCheckerCache.getIfPresent(messageInfo.getSid()); // 刷新存活时间

        ResponseStatus responseStatus = messageInfo.getResponseStatus();
        if (responseStatus == ResponseStatus.SERVER_DISCONNECT) {
            try {
                BaseRequest request = sessionCache.getRequestBySid(messageInfo.getSid());
                FlagEnum flag = Optional.ofNullable(request).map(BaseRequest::getFlag).map(FlagEnum::getFlag).orElse(null);
                if (flag == FlagEnum.END) {
                    ThreadUtil.sleep(50); // 延迟发送客户端断开消息，便于客户端处理
                    messageInfo.setResponseStatus(ResponseStatus.CLIENT_DISCONNECT); // 客户端主动断开
                    messageConsumer.consumer(messageInfo);
                } else {
                    Boolean disconnected = Optional.ofNullable(request)
                            .map(r -> r.getAttributes().getBooleanValue(DISCONNECT)).orElse(null);
                    if (disconnected == Boolean.FALSE) { // 第一次进来，发送断开消息。第二次进这里不发消息
                        request.getAttributes().put(DISCONNECT, Boolean.TRUE); // 已断开完成
                        messageConsumer.consumer(messageInfo);
                    } else if (disconnected == Boolean.TRUE) {
                        return null; // 已发送完，第二次是由微软ws连接关闭收到的消息，无需再消费
                    } else {
                        if (messageInfo.getCauseBySessionStopped() != Boolean.TRUE) {
                            // 异常断开连接
                            messageInfo.setResponseStatus(ResponseStatus.ASR_NOT_FOUND);
                        }
                        messageConsumer.consumer(messageInfo);
                    }
                }
            } finally {
                // 销毁实例
                asrInstanceCache.invalidate(messageInfo.getSid());
                asrActiveCheckerCache.invalidate(messageInfo.getSid());
            }
        } else {
            if (StringUtils.isNotBlank(messageInfo.getData())) {
                // 正常数据处理
                messageConsumer.consumer(messageInfo);
            }
        }
        return messageInfo.getData();
    }

    private void closeSever(RemovalNotification<String, MicrosoftAsr<?>> notification) {
        if (notification != null && notification.getValue() != null) {
            String sid = notification.getKey();
            log.info("微软ASR翻译-关闭资源，sid: {}", sid);
            try {
                frameAccumulator.remove(sid);
                notification.getValue().close();
            } catch (Exception e) {
                log.error("微软ASR翻译-关闭失败, sid: {}", sid, e);
            }
        }
    }
}
