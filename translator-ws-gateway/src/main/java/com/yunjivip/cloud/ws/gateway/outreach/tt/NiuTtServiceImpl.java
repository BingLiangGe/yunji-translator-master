package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.ws.gateway.config.NiuProperty;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 文本翻译服务实现类
 *
 * @author: X-TAN
 * @date: 2021-05-14 13:55
 */
@Slf4j
@Service
public class NiuTtServiceImpl implements TtService {

    @Autowired
    private NiuProperty niuProperty;

    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    private NiuTranslationService niuTranslationService;

    @Override
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("小牛 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        ProviderTtResponse response = niuTranslationService.translation(NiuTtRequest.builder(fromCode, toCode, niuProperty.getHost(), niuProperty.getApiKey()), text);
        if (!response.isSuccess()) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.NIU.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.NIU.name(), time, response.getText()));
        }
    }

    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("小牛SYNC -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        ProviderTtResponse response = niuTranslationService.translation(NiuTtRequest.builder(fromCode, toCode, niuProperty.getHost(), niuProperty.getApiKey()), text);
        long endTime = System.currentTimeMillis();
        log.info("小牛SYNC -> [TT] -> 耗时：{} ms", (endTime - time));
        if (!response.isSuccess()) {
            return null;
        }
        return response.getText();
    }
}
