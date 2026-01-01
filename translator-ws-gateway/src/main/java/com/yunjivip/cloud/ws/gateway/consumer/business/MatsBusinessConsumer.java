package com.yunjivip.cloud.ws.gateway.consumer.business;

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
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MatsCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.MatsRecordComponent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.MatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.MatsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.MatsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author snh
 * @description: 语音合成
 * @date 2022/4/19
 */
@Slf4j
@Component
public class MatsBusinessConsumer implements BusinessConsumer {

    @Autowired
    private MatsCache matsCache;

    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private TtsComponent ttsComponent;

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private MatsRecordComponent matsRecordComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Autowired
    private MonitorComponent monitorComponent;

    @Autowired
    private AsrCache asrCache;

    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            log.info("Masts消费者接受消息:{}", JSON.toJSONString(messageInfo));
            Session session = matsCache.getSession(messageInfo.getSid());
            if (null == session) {
                log.error("[mats-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            MatsResponse response = matsCache.getResponse(messageInfo.getSid());
            MatsRequest request = matsCache.getRequest(session.id().asLongText());
            switch (Objects.requireNonNull(TranslationModeEnum.getEnum(messageInfo.getMode()))) {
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
        } catch (Exception e) {
            log.error("MATS业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    /**
     * tts消息处理
     */
    private void ttsResponse(Session session, MessageInfo messageInfo, MatsRequest request, MatsResponse response) {
        //如果翻译失败，未返回TTS结果，则提示TTS失败
        MatsChannelSelectorVO vo = matsCache.getChannelSelectVO(messageInfo.getSid());
        if (!messageInfo.isSuccess()) {
            log.info("MATS -> [TTS] -> 语音合成失败.");
            //将当前通道加入到需要过滤的通道中
            //ttsCache.putFilter(vo.getTts().getTo().getLangId(), messageInfo.getChannelCode());
            log.info("----------**************************************************************----------");
            log.info("----------**************************************************************----------");
            log.info("----------语音合成失败，当前合成语言id：{}, 翻译通道：{}", response.getTo(), messageInfo.getChannelCode());
            log.info("----------开始切换翻译通道");
            log.info("----------**************************************************************----------");
            log.info("----------**************************************************************----------");
            //重新选举
            vo = channelSelectorService.matsChannelSelector(request.getFrom(), request.getTo(), request.getAuto(), request.getFlow(),
                    request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), request.getTtsFormat(), request.getSeq(), session);
            //如果重新选举的通道为 null 则直接返回失败
            if (vo.getTts() == null) {
                log.info("无语音合成通道可用,语言ID：{}", request.getTo());
                session.sendText(response.toTtsResponse(request.getTo(), null).fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
            }
            matsCache.put(messageInfo.getSid(), session, request, vo);
            log.info("源语言内容：{}, 目标语言内容", response.getText(), response.getTtSourcesText());
            log.info("开始重新合成语音, 内容：{}", response.getTtsText());
            //开始重新合成语音
            ttsComponent.textToVoice(WsApiCodeEnum.MATS, vo.getTts(), messageInfo.getSid(), response.getTtsText(), request.getSound());
        }
        //如果成功则推送成功结果
        else {

            session.sendText(response.toTtsResponse(request.getTo(), messageInfo.getData()).toJSONString());
        }
        //保存合成记录
        matsRecordComponent.saveTtsRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
    }

    /**
     * tt消息处理
     */
    private void ttResponse(Session session, MessageInfo messageInfo, MatsRequest request, MatsResponse response) {
        MatsChannelSelectorVO vo = matsCache.getChannelSelectVO(messageInfo.getSid());
        //如果翻译失败，未返回翻译结果，则提示TT翻译失败
        if (!messageInfo.isSuccess()) {
            log.info("MATS -> [TT] -> Fail.");
            session.sendText(response.toTtResponse(request.getFrom(), request.getTo(), null).fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            //回收缓存
            matsCache.remove(response.getMergerId(), session.id().asLongText());
            //保存翻译记录
            matsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
            return;
        }
        //如果翻译成功则推送成功结果
        session.sendText(response.toTtResponse(request.getFrom(), request.getTo(), messageInfo.getData()).toJSONString());
        //保存翻译记录
        matsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());

        log.info("MATS -> [TT] -> Success, next step [TTS]");
        //发起TTS
        ttsComponent.textToVoice(WsApiCodeEnum.MATS, vo.getTts(), messageInfo.getSid(), messageInfo.getData(), request.getSound());
    }

    /**
     * asr 消息处理
     */
    private void asrResponse(Session session, MessageInfo messageInfo, MatsRequest request, MatsResponse response) {
        MatsChannelSelectorVO vo = matsCache.getChannelSelectVO(messageInfo.getSid());
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        log.info("asr消息响应处理:{},{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request));
        boolean lastFlag = messageInfo.isLast() && request.getLastFlag();
        // 如果返回结果未成功
        if (!messageInfo.isSuccess()) {
            matsCache.mergerSessionEnd(request.getMergerId(), messageInfo.getSid());
            session.sendText(response.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
            //保存识别记录并且移除缓存
            matsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
            record.setStatus(-1);
            record.setAsrResponse(response.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
            record.setAsrConsumeTime(messageInfo.getTime());
            record.setMessage(ResponseStatus.ASR_NOT_FOUND.reasonZh());
            monitorComponent.saveMonitorRecord(record);
            if (messageInfo.isDisConnected()) {
                asrCache.remove(messageInfo.getSid());
                matsCache.remove(messageInfo.getMergerId(), session.id().asLongText());
            }
            return;
        }
        matsCache.putAsrResponse(request.getMergerId(), request.getTimestamp(), messageInfo.getData());
        //如果没有开启流式返回，并且返回的数据不是最终结果，则丢弃
        if (!Objects.equals(request.getFlow(), 1)) {
            //如果是最后一句话，调用tt
            if (messageInfo.isLast()) {
                //更新当前sid的生命周期
                matsCache.mergerSessionEnd(request.getMergerId(), messageInfo.getSid());
            }
            if (request.getLastFlag() && matsCache.allIsEnd(request.getMergerId())) {
                String message = matsCache.getAndRemoveAsrResponse(request.getMergerId());
                session.sendText(response.toAsrResponse(request.getFrom(), messageInfo.isLast(), message).toJSONString());
                //保存asr记录
                matsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
                //调用tt翻译该文本
                ttComponent.translation(WsApiCodeEnum.MATS, vo.getTt(), messageInfo.getSid(), message);
            }
            return;
        }
        //如果开启了流式返回任何成功结果
        session.sendText(response.toAsrResponse(request.getFrom(), lastFlag, messageInfo.getData()).toJSONString());
        //最后一句话更新当前sid的生命周期
        if (messageInfo.isLast()) {
            matsCache.mergerSessionEnd(request.getMergerId(), messageInfo.getSid());
        }
        //如果是最后一句话，释放缓存
        if (request.getLastFlag() && matsCache.allIsEnd(request.getMergerId())) {
            String message = matsCache.getAndRemoveAsrResponse(request.getMergerId());
            response.setText(message);
            //保存asr记录
            matsRecordComponent.saveAsrRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime());
            log.info("MATS -> [ASR] -> success, next step [TT]");
            //调用tt翻译该文本
            ttComponent.translation(WsApiCodeEnum.MATS, vo.getTt(), messageInfo.getSid(), message);
        }
    }
}
