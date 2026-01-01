package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoServer;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoTTRequest;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.config.YouDaoProperty;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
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
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("有道 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        YouDaoTTRequest youDaoTTRequest = YouDaoTTRequest.builder().appKey(youDaoProperty.getAppKey()).subscriptionKey(youDaoProperty.getSecretKey()).host(youDaoProperty.getHost()).text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).build();
        String resText = null;
        try {
            resText = youDaoServer.textToText(youDaoTTRequest);
        } catch (Exception e) {
            log.error("有道 -> [TT] -> 异常：", e);
        }
        if (StringUtils.isBlank(resText)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.YOUDAO.name(), time, resText));
        }
    }

    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("有道SYNC -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        YouDaoTTRequest youDaoTTRequest = YouDaoTTRequest.builder().appKey(youDaoProperty.getAppKey()).subscriptionKey(youDaoProperty.getSecretKey()).host(youDaoProperty.getHost()).text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).build();
        String resText = null;
        try {
            resText = youDaoServer.textToText(youDaoTTRequest);
        } catch (Exception e) {
            log.error("有道SYNC -> [TT] -> action:{}, sid:{}, 异常：{}", action, sid, e);
        }
        long endTime = System.currentTimeMillis();
        log.info("有道SYNC -> [TT] -> 耗时：{} ms", (endTime - time));
        return resText;
    }
}
