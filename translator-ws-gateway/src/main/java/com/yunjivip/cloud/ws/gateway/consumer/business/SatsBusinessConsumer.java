package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.event.EventBus;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtComponent;
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.SatsCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.SatsRecordComponent;
import com.yunjivip.cloud.ws.gateway.event.model.SatsResponseEvent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.SatsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Slf4j
@Service
public class SatsBusinessConsumer implements BusinessConsumer {

    @Autowired
    private SatsCache satsCache;

    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private TtsComponent ttsComponent;

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private SatsRecordComponent satsRecordComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private MonitorComponent monitorComponent;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    private final ThreadLocal<SatsResponse> responseThreadLocal = new ThreadLocal<>();
    /**
     * 请求处理中的状态记录
     */
    private final LoadingCache<String, Multimap<String, TranslationModeEnum>> executeCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(60, TimeUnit.SECONDS)
            .build(new CacheLoader<String, Multimap<String, TranslationModeEnum>>() {
                @Override
                public Multimap<String, TranslationModeEnum> load(@NotNull String sid) {
                    return ArrayListMultimap.create();
                }
            });

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            Session session = satsCache.getSession(messageInfo.getSid());
            if (null == session) {
                log.error("[sats-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            TranslationModeEnum mode = Objects.requireNonNull(TranslationModeEnum.getEnum(messageInfo.getMode()));
            SatsRequest request = satsCache.getRequest(session.id().asLongText());
            SatsResponse response;
            if (mode == TranslationModeEnum.TTS) {
                response = responseThreadLocal.get();
            } else {
                response = satsCache.getResponse(messageInfo.getSid());
            }
            if (request == null || response == null) {
                log.error("[sats-consumer]请求或响应数据已失效, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            try {
                addExecuteRecord(messageInfo.getSid(), messageInfo.getAsrSid(), mode);
                switch (mode) {
                    case ASR:
                        asrResponse(session, messageInfo, request, response);
                        break;
                    case TT:
                        ttResponse(session, messageInfo, request, response);
                        break;
                    case TTS:
                        ttsResponse(session, messageInfo, request, response);
                        break;
                }
            } finally {
                removeExecuteRecord(messageInfo.getSid(), messageInfo.getAsrSid(), mode);
            }
        } catch (Exception e) {
            log.error("SATS业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    /**
     * 预热 TTS 模型
     */
    public void preloadTts(String sid) {
        // 第一次加载时，发送测试TTS请求预热模型
        SatsChannelSelectorVO vo = satsCache.getChannelSelectVO(sid);
        if (vo.getTts() != null) {
            TtsChannelSelectorVO ttsTo = vo.getTts();
            ThreadUtil.execAsync(() -> {
                try {
                    ttsComponent.textToVoice(WsApiCodeEnum.UNKNOWN, ttsTo, sid, "hello", 1);
                    log.info("【SATS】目标语言TTS预热成功。sid: {}, langId: {}, languageCode: {}",
                            sid, ttsTo.getTo().getLangId(), ttsTo.getTo().getLanguageCode());
                } catch (Exception e) {
                    log.error("【SATS】目标语言TTS模型预热失败。sid: {}, {}", sid, ttsTo, e);
                }
            });

            if (!Objects.equals(ttsTo.getTo().getLangId(), vo.getAsr().getFrom().getLangId())) {
                ThreadUtil.execAsync(() -> {
                    TtsChannelSelectorVO ttsFrom = new TtsChannelSelectorVO();
                    ttsFrom.setTo(vo.getAsr().getFrom());
                    ttsFrom.setTranslator(ttsTo.getTranslator());
                    ttsFrom.setFormat(ttsTo.getFormat());
                    ttsFrom.setSeq(ttsTo.getSeq());
                    try {
                        ttsComponent.textToVoice(WsApiCodeEnum.UNKNOWN, ttsTo, sid, "hello", 1);
                        log.info("【SATS】源语言TTS预热成功。sid: {}, langId: {}, languageCode: {}",
                                sid, ttsTo.getTo().getLangId(), ttsTo.getTo().getLanguageCode());
                    } catch (Exception e) {
                        log.error("【SATS】源语言TTS模型预热失败。sid: {}, {}", sid, ttsTo, e);
                    }
                });
            }
        }
    }

    /**
     * tts消息处理
     */
    private void ttsResponse(Session session, MessageInfo messageInfo, SatsRequest request, SatsResponse response) {
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        SatsChannelSelectorVO vo = satsCache.getChannelSelectVO(messageInfo.getSid());
        if (!messageInfo.isSuccess()) {
            log.error("语音合成失败，当前合成语言sid:{},to：{}, 翻译通道：{}", messageInfo.getSid(), response.getTo(), messageInfo.getChannelCode());
            SatsResponse ttsResponse = response.toTtsResponse(response.getTo(), null);
            log.error("无语音合成通道可用,语言ID：{},{},ttsResponse:{}", messageInfo.getSid(), request.getTo(), ttsResponse);
            session.sendText(ttsResponse.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
            record.setStatus(-1);
            record.setTtsResponse(ttsResponse.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
        } else {
            usageCollectionRabbitMq.ttsLengthPush(
                    WsApiCodeEnum.SATS, session, request.getSid(), response.getTo(), vo.getTts().getTranslator().name(), Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank)
                            .map(it -> (long) it.length()).orElse(null)
            );
            SatsResponse ttsResponse = response.toTtsResponse(response.getTo(), messageInfo.getData());
            session.sendText(ttsResponse.toJSONString());
            //发布响应事件
            EventBus.publish(new SatsResponseEvent(ttsResponse));
            record.setStatus(1);
            record.setTtsResponse(response.toTtsResponse(response.getTo(), messageInfo.getData()).toJSONString());
        }
        record.setTtsConsumeTime(messageInfo.getTime());
        monitorComponent.saveMonitorRecord(record);
        //保存合成记录
        satsRecordComponent.saveTtsRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
    }

    /**
     * tt消息处理
     */
    private void ttResponse(Session session, MessageInfo messageInfo, SatsRequest request, SatsResponse response) {
        SatsChannelSelectorVO vo = satsCache.getChannelSelectVO(messageInfo.getSid());
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        //如果翻译失败，未返回翻译结果，则提示TT翻译失败
        if (!messageInfo.isSuccess()) {
            SatsResponse ttResponse = response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), null);
            log.error("SATS -> [TT] -> 翻译失败Fail:{},{},ttResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), ttResponse);
            session.sendText(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            //保存翻译记录
            satsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
            record.setStatus(-1);
            record.setTtResponse(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            record.setTtConsumeTime(messageInfo.getTime());
            monitorComponent.saveMonitorRecord(record);
            return;
        }
        // 推送TT用量记录
        usageCollectionRabbitMq.ttLengthPush(WsApiCodeEnum.SATS,
                session, request.getSid(), vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), vo.getTt().getTranslator().name(),
                Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
        );
        //如果翻译成功则推送成功结果
        SatsResponse ttResponse = response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), messageInfo.getData());
        session.sendText(ttResponse.toJSONString());
        //发布响应事件
        EventBus.publish(new SatsResponseEvent(ttResponse));
        //保存翻译记录
        satsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
        record.setStatus(1);
        record.setTtResponse(response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), messageInfo.getData()).toJSONString());
        record.setTtConsumeTime(messageInfo.getTime());
        //更新缓存中的监控信息
        monitorCache.put(request.getSeq(), record);
        //判断是否开启tts
        if (Objects.equals(request.getTtsEnable(), 1)) {
            response.setTo(vo.getTts().getTo().getLangId()); // 自动检测语言变更，返回tts消息时也需要变更语言ID
            //发起tts
            executeTtsStep(vo.getTts(), response, messageInfo, request.getSound());
        }
    }

    /**
     * asr 消息处理
     */
    private void asrResponse(Session session, MessageInfo messageInfo, SatsRequest request, SatsResponse response) {
        SatsChannelSelectorVO vo = satsCache.getChannelSelectVO(messageInfo.getSid());
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        log.debug("SATS -> [ASR] -> 消息处理, messageInfo：{}, request：{}, response：{}", messageInfo, request, response);
        // 如果返回结果未成功
        if (!messageInfo.isSuccess()) {
            response.clear();
            log.error("asr消息失败响应,messageInfo:{},atsRequest:{},atsResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), response);
            ResponseStatus responseStatus = ObjectUtil.defaultIfNull(messageInfo.getResponseStatus(), ResponseStatus.ASR_NOT_FOUND);
            //保存asr记录
            satsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
            record.setStatus(-1);
            record.setAsrResponse(response.fail(responseStatus).toJSONString());
            record.setMessage(responseStatus.reasonZh());
            record.setAsrConsumeTime(messageInfo.getTime());
            monitorComponent.saveMonitorRecord(record);
            if (messageInfo.isDisConnected()) {
                satsCache.putDisconnectMsg(response.fail(responseStatus));
                removeExecuteRecord(messageInfo.getSid(), messageInfo.getAsrSid(), null);
            } else {
                session.sendText(response.fail(responseStatus).toJSONString());
            }
            return;
        }
        SatsResponse asrResponse = response.toAsrResponse(messageInfo);
        session.sendText(asrResponse.toJSONString());
        //发布响应事件
        EventBus.publish(new SatsResponseEvent(asrResponse));
        //如果是最后一句话，释放缓存
        if (messageInfo.isLast() && messageInfo.getNoMatch() != Boolean.TRUE) {
            // 推送 asr 使用时长
            usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.SATS, session, messageInfo.getSid(), messageInfo.getLangId(), vo.getAsr().getTranslator().name(), messageInfo.getTime());
            //保存asr记录
            satsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
            record.setStatus(1);
            record.setAsrResponse(response.toAsrResponse(messageInfo).toJSONString());
            record.setAsrConsumeTime(messageInfo.getTime());
            //更新缓存中的数据
            monitorCache.put(request.getSeq(), record);
            //tt或tts启用处理
            boolean ttEnable = Objects.equals(request.getTtEnable(), 1);
            boolean ttsEnable = Objects.equals(request.getTtsEnable(), 1);
            if (ttEnable || ttsEnable) {
                //根据检测的语言选择重新设置 tt、tts语言
                Integer toLangId = ObjectUtil.defaultIfNull(messageInfo.getTargetLangId(), request.getTo());
                if (ttEnable) {
                    if (!Objects.equals(vo.getTt().getTo().getLangId(), toLangId)
                            || !Objects.equals(vo.getTt().getFrom().getLangId(), messageInfo.getLangId())) {
                        vo.setTt(channelSelectorService.ttChannelSelector(request.getSeq(), messageInfo.getLangId(), toLangId, session));
                        if (ttsEnable) {
                            vo.setTts(channelSelectorService.ttsChannelSelector(toLangId, request.getTtsFormat(), request.getSeq(), session));
                        }
                    }
                    //调用tt翻译该文本
                    ttComponent.translation(WsApiCodeEnum.SATS, vo.getTt(), messageInfo.getSid(), messageInfo.getData());
                } else {
                    if (!Objects.equals(vo.getTts().getTo().getLangId(), toLangId)) {
                        vo.setTts(channelSelectorService.ttsChannelSelector(toLangId, request.getTtsFormat(), request.getSeq(), session));
                    }
                    response.setTo(vo.getTts().getTo().getLangId()); // 自动检测语言变更，返回tts消息时也需要变更语言ID
                    //发起tts
                    executeTtsStep(vo.getTts(), response, messageInfo, request.getSound());
                }
            }
        }
    }

    private void executeTtsStep(TtsChannelSelectorVO ttsVo, SatsResponse response, MessageInfo messageInfo, Integer sound) {
        String sid = messageInfo.getSid();
        String data = messageInfo.getData();
        SatsResponse copiedResponse = response.copy();
        // 异步发起TTS
        addExecuteRecord(sid, messageInfo.getAsrSid(), TranslationModeEnum.TTS);
        ThreadUtil.execAsync(() -> {
            responseThreadLocal.set(copiedResponse);
            try {
                ttsComponent.textToVoice(WsApiCodeEnum.SATS, ttsVo, sid, data, sound);
            } finally {
                responseThreadLocal.remove();
                removeExecuteRecord(sid, messageInfo.getAsrSid(), TranslationModeEnum.TTS);
            }
        });
    }

    private void addExecuteRecord(String sid, String asrSid, TranslationModeEnum step) {
        executeCache.getUnchecked(sid).put(asrSid, step);
    }

    private void removeExecuteRecord(String sid, String asrSid, TranslationModeEnum step) {
        // 移除任务阶段
        if (step != null) {
            Optional.ofNullable(executeCache.getIfPresent(sid))
                    .ifPresent(multiMap -> multiMap.get(asrSid).remove(step));
        }
        // 判断sid请求是否结束
        SatsResponse disConnectMsg = satsCache.getDisConnectMsg(sid);
        if (disConnectMsg != null && isSidInExecuteCacheEmpty(sid)) {
            Session session = satsCache.getSession(sid);
            session.sendText(disConnectMsg.toJSONString());
            // 移除缓存
            satsCache.remove(sid);
            executeCache.invalidate(sid);
        }
    }

    private boolean isSidInExecuteCacheEmpty(String sid) {
        Multimap<String, TranslationModeEnum> multimap = executeCache.getUnchecked(sid);
        return multimap.asMap().values().stream().allMatch(Collection::isEmpty);
    }
}
