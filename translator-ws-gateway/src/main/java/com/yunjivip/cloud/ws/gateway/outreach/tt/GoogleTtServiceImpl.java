package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.google.GoogleServer;
import com.yunjivip.cloud.starter.provider.google.model.GoogleTTRequest;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.config.GoogleProperty;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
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
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("谷歌 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        GoogleTTRequest googleTTRequest = GoogleTTRequest.builder().text(text).targetLanguageCode(toCode).host(googleProperty.getHost()).key(googleProperty.getApiKey()).build();
        String resText = null;
        try {
            resText = googleServer.textToText(googleTTRequest);
        } catch (Exception e) {
            log.error("谷歌 -> TT -> action：{}, sid：{}, 异常：{}", action, sid, e);
        }
        if (StringUtils.isBlank(resText)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            try {
                JSONObject resObj = JSON.parseObject(resText);
                JSONObject data = resObj.getJSONObject("data");
                if (data != null) {
                    resText = data.getJSONArray("translations").getJSONObject(0).getString("translatedText");
                }
            } catch (Exception e) {
                log.error("抛出异常，证明返回的不是json, 无须处理", e);
            }
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), time, resText));
        }
    }

    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("谷歌SYNC -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        GoogleTTRequest googleTTRequest = GoogleTTRequest.builder().text(text).targetLanguageCode(toCode).host(googleProperty.getHost()).key(googleProperty.getApiKey()).build();
        String resText = null;
        try {
            resText = googleServer.textToText(googleTTRequest);
        } catch (Exception e) {
            log.error("谷歌SYNC -> [TT] -> action：{}, sid：{}, 异常：{}", action, sid, e);
        }
        long endTime = System.currentTimeMillis();
        log.info("谷歌SYNC -> [TT] -> 耗时：{} ms", (endTime - time));
        return resText;
    }
}
