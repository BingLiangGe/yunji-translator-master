package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.property.YouDaoProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoServer;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoTTRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 有道文本翻译服务实现类
 *
 * @author: Caish
 * @date: 2021-07-09
 */
@Slf4j
@Service
public class YouDaoTtServiceImpl implements TtService {
    @Autowired
    private YouDaoProperty youDaoProperty;
    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    private YouDaoServer youDaoServer;

    @Override
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) {
        log.info("有道 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}",
                action, sid, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode(), text);

        long time = System.currentTimeMillis();

        YouDaoTTRequest youDaoTTRequest=YouDaoTTRequest.builder().appKey(youDaoProperty.getAppKey())
                .subscriptionKey(youDaoProperty.getSecretKey())
                .host(youDaoProperty.getHost())
                .text(text)
                .sourcesLanguageCode(vo.getFrom().getLanguageCode())
                .targetLanguageCode(vo.getTo().getLanguageCode())
                .build();
        String resText= youDaoServer.textToText(youDaoTTRequest);
        //失败
        if (!StringUtils.isBlank(resText)) messageConsumer.consumer(
                MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.TT_NOT_FOUND.reasonZh(), auth)
        );
        //成功
        else messageConsumer.consumer(
                MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), time, resText, auth, vo.getFrom().getLangId(),
                        vo.getTo().getLangId(), resText)
        );
        return resText;
    }
}
