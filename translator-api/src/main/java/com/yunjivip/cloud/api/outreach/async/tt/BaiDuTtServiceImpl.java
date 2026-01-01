package com.yunjivip.cloud.api.outreach.async.tt;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.property.BaiDuProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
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
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) {
        log.info("百度 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}",
                action, sid, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode(), text);

        long time = System.currentTimeMillis();

        BaiDuTTRequest baiDuTTRequest = BaiDuTTRequest.builder().appId(baiDuProperty.getTtApiKey())
                .securityKey(baiDuProperty.getTtSecretKey())
                .text(text)
                .sourcesLanguageCode(vo.getFrom().getLanguageCode())
                .targetLanguageCode(vo.getTo().getLanguageCode())
                .host(baiDuProperty.getTtHost()).build();
        String resText = baiduServer.textToText(baiDuTTRequest);
        JSONObject result = JSONObject.parseObject(resText);
        JSONArray jsonArray=  result.getJSONArray("trans_result");
        StringBuffer sb=new StringBuffer("");
        for (int i = 0; i < jsonArray.size(); i++) {
            JSONObject dst=jsonArray.getJSONObject(i);
            sb.append(dst.get("dst")).append("\n");
        }
        resText=sb.toString();
        resText=StringUtils.removeEnd(resText,"\n");
        //失败
        if (StringUtils.isBlank(resText)) messageConsumer.consumer(
                MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.BAIDU.name(), ResponseStatus.TT_NOT_FOUND.reasonZh(), auth)
        );
            //成功
        else messageConsumer.consumer(
                MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.BAIDU.name(), time, text, auth, vo.getFrom().getLangId(),
                        vo.getTo().getLangId(), resText)
        );
        return resText;
    }
}
