package com.yunjivip.cloud.api.outreach.async.asr;

import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.google.GoogleServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GoogleAsyncServiceImpl implements AsyncTransService {

    //    @Autowired
//    private MessageConsumer messageConsumer;
    @Autowired
    private GoogleServer googleServer;

    @Override
    public String send(WsApiCodeEnum action, String sid, AsyncChannelSelectorVO vo, ApiAuthEntity auth) {
        String text = googleServer.voiceToText(vo.getFrom().getLanguageCode(), vo.getBytes(), vo.getFormat());
        long time = System.currentTimeMillis();
        //失败
//        if (StringUtils.isBlank(text)) messageConsumer.consumer(
//                MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh())
//        );
//            //成功
//        else messageConsumer.consumer(
//                MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.GOOGLE.name(), time, text)
//        );
        return text;
    }
}
