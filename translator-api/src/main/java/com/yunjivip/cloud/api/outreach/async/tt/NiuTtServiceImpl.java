package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.property.NiuProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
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
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) {
        log.info("小牛 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}",
                action, sid, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode(), text);
        long time = System.currentTimeMillis();
        //请求第三方
        ProviderTtResponse response = niuTranslationService.translation(
                NiuTtRequest.builder(
                        vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode() + "", niuProperty.getHost(), niuProperty.getApiKey()
                ), text);
        log.info("小牛 -> [TT] -> response:{}",response);
        //失败
        if (!response.isSuccess()) {
            log.info("NIU -> [TT] -> 翻译失败");
            messageConsumer.consumer(
                    MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.NIU.name(), ResponseStatus.TT_NOT_FOUND.reasonZh(), auth)
            );
            //成功
        }else {
            log.info("NIU -> [TT] -> 翻译成功");
            messageConsumer.consumer(
                    MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.GOOGLE.name(), time, text, auth, vo.getFrom().getLangId(),
                            vo.getTo().getLangId(), response.getText())
            );
        }
        if(!response.isSuccess())
            return "失败";
        return response.getText();
    }
}
