package com.yunjivip.cloud.api.outreach.async.asr;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.result.BaiduResult;
import com.yunjivip.cloud.api.property.BaiDuProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.service.auth.BaiduAuthService;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.enums.AsrFileType;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaiDuAsyncServiceImpl implements AsyncTransService {

    @Autowired
    private BaiDuProperty baiDuProperty;

    @Autowired
    private MessageConsumer messageConsumer;

    @DubboReference
    private BaiduAuthService baiduAuthService;

    @Autowired
    private BaiduServer baiduServer;

    /**
     * @Author yang
     * @Description 百度异步ASR服务
     * @Date 2022/12/25  1:57 PM
     **/
    @Override
    public String send(WsApiCodeEnum action, String sid, AsyncChannelSelectorVO vo, ApiAuthEntity auth) {
        long time = System.currentTimeMillis();
        String host = baiDuProperty.getAsrHost();
        String token = baiduAuthService.getToken();
        String cuid = String.format("baidu-asr-%s", sid);
        String languageCode = vo.getFrom().getLanguageCode();
        String result = baiduServer.voiceToText2(host, token, cuid, languageCode, AsrFileType.PCM, vo.getBytes());
        log.info("百度异步ASR服务,host:{},token:{},cuid:{},languageCode:{},result:{}", host, token, cuid, languageCode, result);

        if (StringUtils.isBlank(result)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.BAIDU.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh(), auth));
            return null;
        } else {
            BaiduResult baiduResult = JSONObject.parseObject(result, BaiduResult.class);
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.BAIDU.name(), time, result, auth, vo.getFrom().getLangId(), null, null));
            if (baiduResult.getErr_no() == 0) {
                if (StringUtils.isEmpty(baiduResult.getResult())) {
                    return baiduResult.getResult();
                }
                return baiduResult.getResult().substring(2, baiduResult.getResult().length() - 2);
            }
            return null;
        }
    }
}
