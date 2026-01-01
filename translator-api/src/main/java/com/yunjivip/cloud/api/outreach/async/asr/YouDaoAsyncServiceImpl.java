package com.yunjivip.cloud.api.outreach.async.asr;

import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.api.property.YouDaoProperty;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoServer;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoASRRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Base64;

@Slf4j
@Service
public class YouDaoAsyncServiceImpl implements AsyncTransService {

    @Autowired
    private YouDaoProperty property;
    @Autowired
    private YouDaoServer youDaoServer;

//    @Autowired
//    private MessageConsumer messageConsumer;

    @Override
    public String send(WsApiCodeEnum action, String sid, AsyncChannelSelectorVO vo, ApiAuthEntity auth) {
        long time = System.currentTimeMillis();
        String text = youDaoServer.voiceToText(YouDaoASRRequest.builder()
                .appKey(property.getAppKey())
                .host(property.getHost())
                .subscriptionKey(property.getSecretKey())
                .languageCode(vo.getFrom().getLanguageCode())
                .voice(Base64.getEncoder().encodeToString(vo.getBytes()))
                .build());
        //失败
//        if (StringUtils.isBlank(text)) messageConsumer.consumer(
//                MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh())
//        );
//            //成功
//        else messageConsumer.consumer(
//                MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.YOUDAO.name(), time, text)
//        );
        return text;
    }
}
