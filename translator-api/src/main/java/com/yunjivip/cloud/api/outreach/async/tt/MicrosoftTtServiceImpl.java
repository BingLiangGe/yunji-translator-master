package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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

    @Override
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) {
        log.info("微软 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode(), text);
        long time = System.currentTimeMillis();
        MicrosoftTTRequest microsoftTTRequest = MicrosoftTTRequest.builder().text(text).sourcesLanguageCode(vo.getFrom().getLanguageCode()).targetLanguageCode(vo.getTo().getLanguageCode()).build();
        String result = microsoftServer.textToText(microsoftTTRequest);
        if (!StringUtils.isEmpty(result)) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.TT_NOT_FOUND.reasonZh(), auth));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT.name(), time, result, auth, vo.getFrom().getLangId(), vo.getTo().getLangId(), result));
        }
        return result;
    }
}
