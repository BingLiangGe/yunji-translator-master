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
import com.yunjivip.cloud.ws.gateway.components.AsrComponent;
import com.yunjivip.cloud.ws.gateway.components.TtComponent;
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.cache.AtsCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.monitor.MonitorComponent;
import com.yunjivip.cloud.ws.gateway.components.record.AtsRecordComponent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.lang.work.AsrLanguageWorkCount;
import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AtsResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.AtsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Ats消费者
 *
 * @author: X-TAN
 * @date: 2021-05-11 11:01
 */
@Slf4j
@Component
public class AtsBusinessConsumer implements BusinessConsumer {

    @Autowired
    private AtsCache atsCache;
    @Autowired
    private AsrCache asrCache;
    @Autowired
    private AsrComponent asrComponent;
    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private TtsComponent ttsComponent;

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
    private Map<String, Map<Integer, AsrLanguageWorkCount>> recognitionFailCount = new ConcurrentHashMap<>();

    /**
     * @Author face
     * @Description ats消费者
     * @Date 2021/11/18
     **/
    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            log.info("ats消费者接受消息:{}", JSON.toJSONString(messageInfo));
            Session session = atsCache.getSession(messageInfo.getSid());
            if (null == session) {
                log.error("[ats-consumer]未找到对应的客户端推送管道, 消息：{} ", JSON.toJSONString(messageInfo));
                return;
            }
            AtsResponse response = atsCache.getResponse(messageInfo.getSid());
            AtsRequest request = atsCache.getRequest(session.id().asLongText());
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
            log.error("ATS业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        }
    }

    /**
     * tts消息处理
     */
    private void ttsResponse(Session session, MessageInfo messageInfo, AtsRequest request, AtsResponse response) {
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        AtsChannelSelectorVO vo = atsCache.getChannelSelectVO(messageInfo.getSid());
        if (!messageInfo.isSuccess()) {
            //ttsCache.putFilter(vo.getTts().getTo().getLangId(), messageInfo.getChannelCode());
            log.error("语音合成失败，当前合成语言sid:{},to：{}, 翻译通道：{}", messageInfo.getSid(), response.getTo(), messageInfo.getChannelCode());
            vo = channelSelectorService.atsChannelSelector(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(),
                    request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), request.getTtsFormat(), request.getSeq(), session);
            if (vo.getTts() == null) {
                AtsResponse ttsResponse = response.toTtsResponse(request.getTo(), null);
                log.error("无语音合成通道可用,语言ID：{},{},ttsResponse:{}", messageInfo.getSid(), request.getTo(), ttsResponse);
                session.sendText(ttsResponse.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
                record.setStatus(-1);
                record.setTtsResponse(ttsResponse.fail(ResponseStatus.TTS_NOT_FOUND).toJSONString());
                record.setTtsConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
            } else {
                atsCache.put(messageInfo.getSid(), session, request, vo);
                log.info("源语言内容：{},{}, 目标语言内容:{}", messageInfo.getSid(), response.getText(), response.getTtSourcesText());
                ttsComponent.textToVoice(WsApiCodeEnum.ATS, vo.getTts(), messageInfo.getSid(), response.getTtsText(), request.getSound());
            }
        } else {
            usageCollectionRabbitMq.ttsLengthPush(
                    WsApiCodeEnum.ATS, session, request.getSid(), request.getTo(), vo.getTts().getTranslator().name(), Optional.ofNullable(messageInfo.getData()).filter(StringUtils::isNotBlank)
                            .map(it -> (long) it.length()).orElse(null)
            );
            session.sendText(response.toTtsResponse(request.getTo(), messageInfo.getData()).toJSONString());
            record.setStatus(1);
            record.setTtsResponse(response.toTtsResponse(request.getTo(), messageInfo.getData()).toJSONString());
            record.setTtsConsumeTime(messageInfo.getTime());
            monitorComponent.saveMonitorRecord(record);
        }
        //保存合成记录
        response.setSid(request.getSid());
        response.setSeq(request.getSeq());
        atsRecordComponent.saveTtsRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary(), request.getDc());
    }

    /**
     * tt消息处理
     */
    private void ttResponse(Session session, MessageInfo messageInfo, AtsRequest request, AtsResponse response) {
        AtsChannelSelectorVO vo = atsCache.getChannelSelectVO(messageInfo.getSid());
        TransMonitorRecordVO record = monitorCache.getRecord(request.getSeq());
        //如果翻译失败，未返回翻译结果，则提示TT翻译失败
        if (!messageInfo.isSuccess()) {
            AtsResponse ttResponse = response.toTtResponse(vo.getTt().getFrom().getLangId(), vo.getTt().getTo().getLangId(), null);
            log.error("ATS -> [TT] -> 翻译失败Fail:{},{},ttResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(request), ttResponse);
            session.sendText(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            //回收缓存
            atsCache.remove(messageInfo.getSid());
            //保存翻译记录
            atsRecordComponent.saveTtRecord(session, response, messageInfo.getChannelCode(), messageInfo.getTime(), messageInfo.isNewDictionary());
            record.setStatus(-1);
            record.setTtResponse(ttResponse.fail(ResponseStatus.TT_NOT_FOUND).toJSONString());
            record.setTtConsumeTime(messageInfo.getTime());
            monitorComponent.saveMonitorRecord(record);
            return;
        }
        // 推送TT扣费
        usageCollectionRabbitMq.ttLengthPush(WsApiCodeEnum.ATS,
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
        //发起TTS
        ttsComponent.textToVoice(WsApiCodeEnum.ATS, vo.getTts(), messageInfo.getSid(), messageInfo.getData(), request.getSound());
    }

    /**
     * asr 消息处理
     */
    private void asrResponse(Session session, MessageInfo messageInfo, AtsRequest atsRequest, AtsResponse atsResponse) {
        try {
            AtsChannelSelectorVO vo = atsCache.getChannelSelectVO(messageInfo.getSid());
            //识别失败，开始计数
            //Map<Integer, AsrLanguageWorkCount> languageCount = recognitionFailCount.get(vo.getAsr().getTranslator().name());
            log.info("asr消息响应处理:{},{}", JSON.toJSONString(messageInfo), JSON.toJSONString(atsRequest));
            TransMonitorRecordVO record = monitorCache.getRecord(atsRequest.getSeq());
            if (!messageInfo.isSuccess()) {
                log.error("asr消息响应失败,messageInfo:{},atsRequest:{},atsResponse:{}", JSON.toJSONString(messageInfo), JSON.toJSONString(atsRequest), atsResponse);
                session.sendText(atsResponse.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                //保存识别记录并且移除缓存
                atsRecordComponent.saveAsrRecord(session, atsResponse, messageInfo.getChannelCode(), messageInfo.getTime());
                record.setStatus(-1);
                record.setMessage(ResponseStatus.ASR_NOT_FOUND.reasonZh());
                record.setAsrResponse(atsResponse.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                monitorComponent.saveMonitorRecord(record);
                if (messageInfo.isDisConnected()) {
                    asrCache.remove(messageInfo.getSid());
                    atsCache.remove(messageInfo.getSid());
                }
                return;
                /*if(languageCount==null){
                    //初始化
                    languageCount=new ConcurrentHashMap<>();
                    recognitionFailCount.put(vo.getAsr().getTranslator().name(),languageCount);
                }
                AsrLanguageWorkCount workCount = languageCount.get(vo.getAsr().getFrom().getLangId());
                if(workCount==null){
                    workCount = new AsrLanguageWorkCount();
                    workCount.setLangId(vo.getAsr().getFrom().getLangId());
                    workCount.setCount(new AtomicInteger(1));
                    workCount.setLastTime(System.currentTimeMillis());
                    languageCount.put(vo.getAsr().getFrom().getLangId(),workCount);
                }*/

                //如果计数到达 5
                /*if(workCount.getCount().get()>=5){
                    //加入过滤通道
                    asrCache.putFilter(vo.getAsr().getFrom().getLangId(),vo.getAsr().getTranslator().name());
                    log.info("----------**************************************************************----------");
                    log.info("----------**************************************************************----------");
                    log.info("----------语音识别失败，当前识别语言id：{}, 翻译通道：{}",atsResponse.getFrom(),messageInfo.getChannelCode());
                    log.info("----------开始切换识别通道");
                    log.info("----------**************************************************************----------");
                    log.info("----------**************************************************************----------");
                    AsrChannelSelectorVO asrChannelSelectorVO = channelSelectorService.asrChannelSelector(atsRequest.getFrom(), atsRequest.getAsrFormat());
                    if(asrChannelSelectorVO==null){
                        log.error("ATS -> [ASR] -> [未找到有效的翻译通道] -> 语言ID：{}",atsRequest.getFrom());
                        session.sendText(atsResponse.fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                        //保存识别记录并且移除缓存
                        atsRecordComponent.saveAsrRecord(session, atsResponse,messageInfo.getChannelCode(), messageInfo.getTime());
                        return;
                    }
                    //删除原来的缓存
    //                asrCache.remove(messageInfo.getSid());

                    //切换通道之后如果是最后一句话,直接调用第三方
                    if(messageInfo.isLast()){
                        List<byte[]> auditBytes = asrCache.getAuditBytes(messageInfo.getSid());
                        //Start
                        asrComponent.start(WsApiCodeEnum.ATS,messageInfo.getSid(),asrChannelSelectorVO);
                        //Doing
                        auditBytes.forEach(bytes ->{
                            asrComponent.doing(messageInfo.getSid(),bytes,asrChannelSelectorVO.getTranslator());
                        });
                        //End
                        asrComponent.end(WsApiCodeEnum.ATS,messageInfo.getSid(),asrChannelSelectorVO);
                        return;
                    }
                }else{
                    //计数
                    log.error("ATS -> [ASR] -> [语音识别失败] -> 语言ID：{}, 当前翻译通道：{}, 当前计数次数：{}"
                            ,vo.getAsr().getFrom().getLangId()
                            ,vo.getAsr().getTranslator().name(),workCount.getCount().incrementAndGet());
                    workCount.setLangId(vo.getAsr().getFrom().getLangId());
                    workCount.setLastTime(System.currentTimeMillis());
                    log.error("ATS -> [ASR] -> [当前记录翻译失败者详情] -> {}",recognitionFailCount);
                    session.sendText(atsResponse.toAsrResponse(atsRequest.getFrom(),messageInfo.isLast(),null).fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                    atsCache.remove(messageInfo.getSid(),session.id().asLongText());
                    //保存识别记录并且移除缓存
                    atsRecordComponent.saveAsrRecord(session,atsResponse,messageInfo.getChannelCode(),messageInfo.getTime());
                    return;
                }*/

                //            session.sendText(atsResponse.toAsrResponse(atsRequest.getFrom(), messageInfo.isLast(), null).fail(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                //            //回收缓存
                //            atsCache.remove(messageInfo.getSid(), session.id().asLongText());
                //            //保存asr记录
                //            atsRecordComponent.saveAsrRecord(session, atsResponse, messageInfo.getChannelCode(), messageInfo.getTime());
                //            return;
            }
            //如果没有开启流式返回，并且返回的数据不是最终结果，则丢弃
            if (!Objects.equals(atsRequest.getFlow(), 1)) {
                //如果是最后一句话，调用tt
                if (messageInfo.isLast()) {
                    // 推送 asr 使用时长
                    Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                    usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.ATS, session, messageInfo.getSid(), messageInfo.getLangId(), vo.getAsr().getTranslator().name(), asrUsageDuration);
                    session.sendText(atsResponse.toAsrResponse(messageInfo.getLangId(), messageInfo.isLast(), messageInfo.getData()).toJSONString());
                    atsRecordComponent.saveAsrRecord(session, atsResponse, messageInfo.getChannelCode(), messageInfo.getTime());
                    record.setStatus(1);
                    record.setAsrResponse(atsResponse.toAsrResponse(messageInfo.getLangId(), messageInfo.isLast(), messageInfo.getData()).toJSONString());
                    record.setAsrConsumeTime(messageInfo.getTime());
                    //更新缓存中的数据
                    monitorCache.put(atsRequest.getSeq(), record);
                    //根据检测的语言选择重新设置 tt、tts语言
                    AtsChannelSelectorVO selectorVO = channelSelectorService.atsChannelSelector(messageInfo.getLangId(),
                            ObjectUtil.defaultIfNull(messageInfo.getTargetLangId(), atsRequest.getTo()),
                            atsRequest.getAuto(), atsRequest.getFlow(), atsRequest.getDetectMode(), atsRequest.getAsrFormat(),
                            atsRequest.getExtraParams(), atsRequest.getTtsFormat(), atsRequest.getSeq(), session);
                    vo.setTt(selectorVO.getTt());
                    vo.setTts(selectorVO.getTts());
                    //调用tt翻译该文本
                    ttComponent.translation(WsApiCodeEnum.ATS, vo.getTt(), messageInfo.getSid(), messageInfo.getData());
                }
                return;
            }
            //如果开启了流式返回任何成功结果
            session.sendText(atsResponse.toAsrResponse(messageInfo.getLangId(), messageInfo.getSid(), messageInfo.getAsrSid(), messageInfo.isLast(), messageInfo.getData()).toJSONString());
            //如果是最后一句话，释放缓存
            if (messageInfo.isLast()) {
                // 推送 asr 使用时长
                Long asrUsageDuration = asrCache.getAsrUsageDuration(messageInfo.getSid());
                usageCollectionRabbitMq.asrUsageDurationPush(WsApiCodeEnum.ATS, session, messageInfo.getSid(), messageInfo.getLangId(), vo.getAsr().getTranslator().name(), asrUsageDuration);
                atsRecordComponent.saveAsrRecord(session, atsResponse, messageInfo.getChannelCode(), messageInfo.getTime());
                record.setStatus(1);
                record.setAsrResponse(atsResponse.toAsrResponse(messageInfo.getLangId(), messageInfo.isLast(), messageInfo.getData()).toJSONString());
                record.setAsrConsumeTime(messageInfo.getTime());
                //更新缓存中的数据
                monitorCache.put(atsRequest.getSeq(), record);
                //asr重新计时
                asrCache.started(messageInfo.getSid());
                //根据检测的语言选择重新设置 tt、tts语言
                AtsChannelSelectorVO selectorVO = channelSelectorService.atsChannelSelector(messageInfo.getLangId(),
                        ObjectUtil.defaultIfNull(messageInfo.getTargetLangId(), atsRequest.getTo()),
                        atsRequest.getAuto(), atsRequest.getFlow(), atsRequest.getDetectMode(), atsRequest.getAsrFormat(),
                        atsRequest.getExtraParams(), atsRequest.getTtsFormat(), atsRequest.getSeq(), session);
                vo.setTt(selectorVO.getTt());
                vo.setTts(selectorVO.getTts());
                //调用tt翻译该文本
                ttComponent.translation(WsApiCodeEnum.ATS, vo.getTt(), messageInfo.getSid(), messageInfo.getData());
            }
        } catch (Exception e) {
            log.error("asr响应消息处理异常:{},{}", JSON.toJSONString(messageInfo), JSON.toJSONString(atsRequest), e);
        }
    }
}
