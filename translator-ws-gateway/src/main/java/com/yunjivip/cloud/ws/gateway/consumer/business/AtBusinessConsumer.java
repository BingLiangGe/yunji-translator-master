package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtComponent;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.cache.AtCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.AtsRecordComponent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.AtRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AtResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.AtChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;


/**
 * At消费者
 * <p>
 * Created by mike on 2025/03/21
 *
 * @see BusinessConsumer
 */
@Slf4j
@Component
public class AtBusinessConsumer implements BusinessConsumer {

    @Autowired
    private AtCache atCache;
    @Autowired
    private AsrCache asrCache;
    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private MonitorComponent monitorComponent;

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private AtsRecordComponent atsRecordComponent;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            Session session = atCache.getSession(messageInfo.getSid());
            if (null == session) {
                log.error("[at-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            AtResponse response = atCache.getResponse(messageInfo.getSid());
            AtRequest request = atCache.getRequest(session.id().asLongText());
            switch (Objects.requireNonNull(TranslationModeEnum.getEnum(messageInfo.getMode()))) {
                case ASR:
                    asrResponse(session, messageInfo, request, response);
                    break;
                case TT:
                    ttResponse(session, messageInfo, request, response);
                    break;
            }
        } catch (Exception e) {
            log.error("AT业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    /**
     * tt消息处理
     */
    private void ttResponse(Session session, MessageInfo messageInfo, AtRequest request, AtResponse response) {
        AtChannelSelectorVO vo = atCache.getChannelSelectVO(messageInfo.getSid());
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        //如果翻译失败，未返回翻译结果，则提示TT翻译失败
        if (!messageInfo.isSuccess()) {
            AtResponse ttResponse = response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), null);
            log.error("AT -> [TT] -> 翻译失败Fail:{},{},ttResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), ttResponse);
            session.sendText(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            //回收缓存
            atCache.remove(messageInfo.getSid());
            //保存翻译记录
            atsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
            record.setStatus(-1);
            record.setTtResponse(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            record.setTtConsumeTime(messageInfo.getTime());
            monitorComponent.saveMonitorRecord(record);
            return;
        }
        // 推送TT扣费
        usageCollectionRabbitMq.ttLengthPush(WsApiCodeEnum.AT,
                session, request.getSid(), vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), vo.getTt().getTranslator().name(),
                Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
        );
        //如果翻译成功则推送成功结果
        session.sendText(response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), messageInfo.getData()).toJSONString());
        //保存翻译记录
        atsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
        record.setStatus(1);
        record.setTtResponse(response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), messageInfo.getData()).toJSONString());
        record.setTtConsumeTime(messageInfo.getTime());
        //更新缓存中的监控信息
        monitorCache.put(request.getSeq(), record);
    }

    /**
     * asr 消息处理
     */
    private void asrResponse(Session session, MessageInfo messageInfo, AtRequest request, AtResponse response) {
        try {
            AtChannelSelectorVO vo = atCache.getChannelSelectVO(messageInfo.getSid());
            //识别失败，开始计数
            TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
            if (!messageInfo.isSuccess()) {
                log.error("asr消息响应失败,messageInfo:{},atRequest:{},atResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), response);
                ResponseStatus responseStatus = ObjectUtil.defaultIfNull(messageInfo.getResponseStatus(), ResponseStatus.ASR_NOT_FOUND);
                session.sendText(response.fail(responseStatus).toJSONString());
                //保存识别记录并且移除缓存
                atsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
                record.setStatus(-1);
                record.setMessage(responseStatus.reasonZh());
                record.setAsrResponse(response.fail(responseStatus).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
                if (messageInfo.isDisConnected()) {
                    asrCache.remove(messageInfo.getSid());
                    atCache.remove(messageInfo.getSid());
                }
                return;
            }
            //如果没有开启流式返回，并且返回的数据不是最终结果，则丢弃
            if (!Objects.equals(request.getFlow(), 1)) {
                //如果是最后一句话，调用tt
                if (messageInfo.isLast()) {
                    // 推送 asr 使用时长
                    Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                    usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.AT, session, messageInfo.getSid(), messageInfo.getLangId(), vo.getAsr().getTranslator().name(), asrUsageDuration);
                    session.sendText(response.toAsrResponse(messageInfo).toJSONString());
                    atsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
                    record.setStatus(1);
                    record.setAsrResponse(response.toAsrResponse(messageInfo).toJSONString());
                    record.setAsrConsumeTime(messageInfo.getTime());
                    //更新缓存中的数据
                    monitorCache.put(request.getSeq(), record);
                    //根据检测的语言选择重新设置 tt 语言
                    AtChannelSelectorVO selectorVO = channelSelectorService.atChannelSelector(request.getSeq(), messageInfo.getLangId(),
                            ObjectUtil.defaultIfNull(messageInfo.getTargetLangId(), request.getTo()),
                            request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), session);
                    vo.setTt(selectorVO.getTt());
                    //调用tt翻译该文本
                    ttComponent.translation(WsApiCodeEnum.AT, vo.getTt(), messageInfo.getSid(), messageInfo.getData());
                }
                return;
            }
            //如果开启了流式返回任何成功结果
            session.sendText(response.toAsrResponse(messageInfo).toJSONString());
            //如果是最后一句话，释放缓存
            if (messageInfo.isLast()) {
                // 推送 asr 使用时长
                Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.AT, session, messageInfo.getSid(), messageInfo.getLangId(), vo.getAsr().getTranslator().name(), asrUsageDuration);
                atsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
                record.setStatus(1);
                record.setAsrResponse(response.toAsrResponse(messageInfo).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                //更新缓存中的数据
                monitorCache.put(request.getSeq(), record);
                //asr重新计时
                asrCache.started(messageInfo.getSid());
                //根据检测的语言选择重新设置 tt 语言
                AtChannelSelectorVO selectorVO = channelSelectorService.atChannelSelector(request.getSeq(), messageInfo.getLangId(),
                        ObjectUtil.defaultIfNull(messageInfo.getTargetLangId(), request.getTo()),
                        request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), session);
                vo.setTt(selectorVO.getTt());
                //调用tt翻译该文本
                ttComponent.translation(WsApiCodeEnum.AT, vo.getTt(), messageInfo.getSid(), messageInfo.getData());
            }
        } catch (Exception e) {
            log.error("asr响应消息处理异常:{},{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), e);
        }
    }
}
