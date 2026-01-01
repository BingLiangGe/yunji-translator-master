package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.config.BaiDuProperty;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 百度文本翻译服务实现类
 *
 * @author: caish
 * @date: 2021-07-09
 */
@Slf4j
@Service
public class BaiDuTtServiceImpl implements TtService {


    @Autowired
    private BaiDuProperty baiDuProperty;

    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    private BaiduServer baiduServer;

    @Override
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("百度 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        if(StringUtils.isEmpty(text)){
            log.error("百度翻译，请求翻译文本为空:{},{},{}", action, sid,text);
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.BAIDU.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
            return;
        }
        long time = System.currentTimeMillis();
        BaiDuTTRequest baiDuTTRequest = BaiDuTTRequest.builder().appId(baiDuProperty.getTtApiKey()).securityKey(baiDuProperty.getTtSecretKey()).text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).host(baiDuProperty.getTtHost()).build();
        String resText = null;
        try {
            resText = baiduServer.textToText(baiDuTTRequest);
        } catch (Exception e) {
            log.error("百度 -> [TT] -> action:{}, sid:{}, 异常：{}", action, sid, e);
        }
        if (StringUtils.isBlank(resText)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.BAIDU.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            JSONObject result = JSONObject.parseObject(resText);
            JSONArray trans_result = result.getJSONArray("trans_result");
            StringBuffer sb = new StringBuffer("");
            for (Object trans : trans_result) {
                JSONObject transJson = (JSONObject) trans;
                String dst = transJson.getString("dst");
                sb.append(dst).append("\n");
            }
            String resultText = sb.toString();
            resultText = StringUtils.removeEnd(resultText, "\n");
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.BAIDU.name(), time, resultText));
        }
    }

    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("百度SYNC -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        BaiDuTTRequest baiDuTTRequest = BaiDuTTRequest.builder().appId(baiDuProperty.getTtApiKey()).securityKey(baiDuProperty.getTtSecretKey()).text(text).sourcesLanguageCode(fromCode).targetLanguageCode(toCode).host(baiDuProperty.getTtHost()).build();
        String resText = null;
        try {
            resText = baiduServer.textToText(baiDuTTRequest);
        } catch (Exception e) {
            log.error("百度SYNC -> [TT] -> action：{}, sid：{}, 异常：{}", action, sid, e);
            return null;
        }
        long endTime = System.currentTimeMillis();
        log.info("百度SYNC -> [TT] -> 耗时：{} ms", (endTime - time));
        if (StringUtils.isBlank(resText)) {
            return null;
        }
        JSONObject result = JSONObject.parseObject(resText);

        String errorCode = result.getString("error_code");
        if (StringUtils.isNotBlank(errorCode)) {
            log.error("百度SYNC -> [TT] -> 翻译失败, 原因：errorCode={}, errorMsg={}", errorCode, result.getString("error_msg"));
            return null;
        }
        JSONArray trans_result = (JSONArray) result.get("trans_result");
        StringBuffer sb = new StringBuffer("");
        for (Object trans : trans_result) {
            JSONObject transJson = (JSONObject) trans;
            String dst = transJson.getString("dst");
            sb.append(dst).append("\n");
        }
        String resultText = sb.toString();
        resultText = StringUtils.removeEnd(resultText, "\n");
        return resultText;
    }
}
