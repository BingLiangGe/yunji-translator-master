package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.TsCache;
import com.yunjivip.cloud.ws.gateway.components.record.TtRecordComponent;
import com.yunjivip.cloud.ws.gateway.components.record.TtsRecordComponent;
import com.yunjivip.cloud.ws.gateway.model.request.TsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.TsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.TsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;

/**
 * Ts消费者
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:26
 */
@Slf4j
@Service
public class TsBusinessConsumer implements BusinessConsumer {

    @Autowired
    private TsCache tsCache;
    @Autowired
    private TtsComponent ttsComponent;
    @Autowired
    private TtRecordComponent ttRecordComponent;
    @Autowired
    private TtsRecordComponent ttsRecordComponent;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    /**
     * @Author yang
     * @Description TT业务消费者
     * @Date 2022/11/13  10:25 PM
     **/
    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            String sid = messageInfo.getSid();
            Session session = tsCache.getSession(sid);
            if (null == session) {
                log.error("[ts-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            TsResponse response = tsCache.getResponse(sid);
            TsRequest request = tsCache.getRequest(sid);
            if (request == null || response == null) {
                log.error("[ts-consumer]请求或响应数据已失效, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            switch (Objects.requireNonNull(TranslationModeEnum.getEnum(messageInfo.getMode()))) {
                case TT:
                    ttConsume(messageInfo, session, request, response);
                    break;
                case TTS:
                    ttsConsume(messageInfo, session, request, response);
                    break;
            }
        } catch (Exception e) {
            log.error("TT业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    private void ttConsume(MessageInfo messageInfo, Session session, TsRequest request, TsResponse response) {
        TsChannelSelectorVO vo = tsCache.getSelectorVO(request.getSid());
        if (messageInfo.isSuccess()) {
            // 推送TT扣费
            usageCollectionRabbitMq.ttLengthPush(
                    WsApiCodeEnum.TS, session, request.getSid(), request.getFrom(), request.getTo(), vo.getTt().getTranslator().name(),
                    Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
            );
            response.setText(messageInfo.getData()); // 保存tt翻译结果
            if (request.isAsync()) {
                response.setStep(TranslationModeEnum.TT);
                session.sendText(response.toString());
            }
            if (StrUtil.isNotBlank(response.getText())) {
                ttsComponent.textToVoice(WsApiCodeEnum.getAction(request.getAction()), vo.getTts(), request.getSid(), response.getText(), request.getSound());
            }
        } else {
            log.error("TT业务消费者,翻译失败，当前翻译sid:{},语言id：{}, 翻译通道：{},response:{}", request.getSid(), request.getTo(), messageInfo.getChannelCode(), response);
            session.sendText(response.fail(ResponseStatus.TT_NOT_FOUND).toString());
            tsCache.remove(request.getSid());
        }
        //移除该请求所有的缓存
        ttRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), response.toTtResponse(), messageInfo.getTime(), messageInfo.isNewDictionary());
    }

    private void ttsConsume(MessageInfo messageInfo, Session session, TsRequest request, TsResponse response) {
        TsChannelSelectorVO vo = tsCache.getSelectorVO(request.getSid());

        if (messageInfo.isSuccess()) {
            response.setUrl(messageInfo.getData()); // 设置 tts url
            if (request.isAsync()) {
                response.setText(null);
                response.setStep(TranslationModeEnum.TTS);
            }
            session.sendText(response.toString());
            // 推送TTS扣费
            usageCollectionRabbitMq.ttsLengthPush(
                    WsApiCodeEnum.TS, session, request.getSid(), response.getTo(), vo.getTts().getTranslator().name(),
                    Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank).map(it -> (long) it.length()).orElse(null)
            );
            //保存合成记录
            ttsRecordComponent.saveRecordAndRemoveCache(session, messageInfo.getChannelCode(), response.toTtsResponse(), messageInfo.getTime(), messageInfo.isNewDictionary());
        } else {
            log.error("语音合成失败，当前合成语言sid:{},to：{}, 翻译通道：{}", messageInfo.getSid(), response.getTo(), messageInfo.getChannelCode());
            session.sendText(response.fail(ResponseStatus.TTS_NOT_FOUND).toString());
        }
        tsCache.remove(request.getSid());
    }
}
