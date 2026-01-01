package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.property.GoogleProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.google.GoogleServer;
import com.yunjivip.cloud.starter.provider.google.model.GoogleTTRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 谷歌文本翻译服务实现类
 *
 * @author: Caish
 * @date: 2021-07-09
 */
@Slf4j
@Service
public class GoogleTtServiceImpl implements TtService {


    @Autowired
    private GoogleProperty googleProperty;
    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    private GoogleServer googleServer;

    @Override
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) {

        log.info("谷歌 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}",
                action, sid, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode(), text);

        long time = System.currentTimeMillis();
        GoogleTTRequest googleTTRequest = GoogleTTRequest.builder().text(text)
                .targetLanguageCode(vo.getTo().getLanguageCode())
                .host(googleProperty.getHost())
                .key(googleProperty.getApiKey())
                .build();

        String resText = googleServer.textToText(googleTTRequest);

        //失败
        if (!StringUtils.isBlank(resText)) messageConsumer.consumer(
                MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.TT_NOT_FOUND.reasonZh(), auth)
        );
            //成功
        else messageConsumer.consumer(
                MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), time, resText, auth, vo.getFrom().getLangId(),
                        vo.getTo().getLangId(), resText)
        );
        return resText;
    }
}
