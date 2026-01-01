package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.google.GoogleServer;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GoogleAsrServiceImpl implements AsrService {

    @Autowired
    private AsrContext asrContext;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private GoogleServer googleServer;

    /**
     * @Author yang
     * @Description 谷歌ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            log.info("谷歌 -> [ASR -> START] -> action:{}, sid:{}, language:{}", action, sid, JSON.toJSONString(vo));
            asrContext.init(sid);
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            log.info("谷歌 -> [ASR -> END] -> action:{}, sid:{}", action, sid);
            byte[] audio = asrContext.getAudio(sid);
            long time = System.currentTimeMillis();
//            JSONObject transJson=new JSONObject();
//            transJson.put("langCode",vo.getFrom().getLanguageCode());
//            transJson.put("voice",audio);
            String text = null;
            try {
                //text = OkUtil.instance("http://47.240.166.150:5666/google/asr").body(transJson.toJSONString().getBytes()).method(HttpMethod.POST).contentType("application/json;charset=utf-8").execute();
                text = googleServer.voiceToText(vo.getFrom().getLanguageCode(), audio, vo.getFormat());
                log.info("谷歌 -> [ASR -> Result] ：{}", text);
            } catch (Exception e) {
                log.error("谷歌 -> [ASR] 翻译失败");
            }
            asrContext.invalidate(sid);
            if (StringUtils.isBlank(text)) {
                messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            } else {
                messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.GOOGLE.name(), time, text));
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        asrContext.add(sid, bytes);
    }
}
