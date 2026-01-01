package com.yunjivip.cloud.ws.gateway.outreach.ld;

import cn.hutool.core.convert.Convert;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.outreach.ld.base.LdService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 微软文本翻译服务实现类
 */
@Slf4j
@Service
public class MicrosoftLdServiceImpl implements LdService {
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private MicrosoftServer microsoftServer;

    /**
     * 微软LD服务
     **/
    @Override
    public void textToDetection(WsApiCodeEnum action, Integer from, Integer to, String sid, List<String> textList) {
        log.info("微软LD服务,action:{},sid:{},textList:{}", action, sid, textList);
        String result = Convert.toStr(microsoftServer.textToDetectionJson(textList, from, to));
        if (StringUtils.isBlank(result)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.LD, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.LD_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.LD, TranslatorNameEnum.MICROSOFT.name(), System.currentTimeMillis(), result));
        }
    }
}
