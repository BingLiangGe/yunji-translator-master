package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.AudioConvertUtil;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoServer;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoASRRequest;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import com.yunjivip.cloud.ws.gateway.config.YouDaoProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Slf4j
@Service
public class YouDaoAsrServiceImpl implements AsrService {

    @Autowired
    private AsrContext asrContext;
    @Autowired
    private YouDaoProperty property;
    @Autowired
    private YouDaoServer youDaoServer;
    @Autowired
    private MessageConsumer messageConsumer;

    /**
     * @Author yang
     * @Description 有道ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            log.info("有道 -> [ASR -> START] -> action:{}, sid:{}, language:{}", action, sid, JSON.toJSONString(vo));
            asrContext.init(sid);
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            log.info("有道 -> [ASR -> END] -> action:{}, sid:{}", action, sid);
            byte[] audio = asrContext.getAudio(sid);
            audio = AudioConvertUtil.INSTANCE.formatConvert(audio, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.WAV, AudioRateEnum.RATE_16000);
            long time = System.currentTimeMillis();
            String text = null;
            try {
                text = youDaoServer.voiceToText(YouDaoASRRequest.builder().appKey(property.getAppKey()).host(property.getHost()).subscriptionKey(property.getSecretKey()).languageCode(vo.getFrom().getLanguageCode()).voice(Base64.getEncoder().encodeToString(audio)).build());
            } catch (Exception e) {
                log.error("有道 -> [ASR] -> action:{}, sid:{}, 异常:{}", action, sid, e);
            }
            asrContext.invalidate(sid);
            if (StringUtils.isBlank(text)) {
                messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            } else {
                messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.YOUDAO.name(), time, text));
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        asrContext.add(sid, bytes);
    }
}
