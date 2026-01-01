package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.service.auth.MicrosoftAuthService;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTRequest;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 微软文本翻译服务实现类
 *
 * @author: Caish
 * @date: 2021-07-09
 */
@Slf4j
@Service
public class MicrosoftTtServiceImpl implements TtService {
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private MicrosoftServer microsoftServer;

    /**
     * @Author ethon
     * @Description 微软TT服务
     * @Date 2023/10/9  4:58 PM
     **/
    @Override
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("微软TT服务,[TT],action:{},sid:{},fromCode:{},toCode:{},text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        MicrosoftTTRequest microsoftTTRequest = MicrosoftTTRequest.builder().text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).build();
        String resText = microsoftServer.textToText(microsoftTTRequest);
        if (StringUtils.isBlank(resText)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT.name(), time, resText));
        }
    }

    /**
     * @Author ethon
     * @Description 微软TT服务同步
     * @Date 2023/10/9  4:58 PM
     **/
    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("微软TT服务同步,[TT],action:{},sid:{},fromCode:{},toCode:{},text:{}", action, sid, fromCode, toCode, text);
        MicrosoftTTRequest microsoftTTRequest = MicrosoftTTRequest.builder().text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).build();
        return microsoftServer.textToText(microsoftTTRequest);
    }
}
