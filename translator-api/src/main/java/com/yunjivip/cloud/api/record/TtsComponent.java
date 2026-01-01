package com.yunjivip.cloud.api.record;

import com.yunjivip.cloud.api.factory.TtsFactory;
import com.yunjivip.cloud.api.lang.ChannelSelectorService;
import com.yunjivip.cloud.api.outreach.model.TtsChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtsRequest;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * TtsComponent tts组件
 * <p>
 * Created by mike on 2025/04/19
 */
@Slf4j
@Component
public class TtsComponent {
    @Autowired
    private TtsFactory ttsFactory;
    @Autowired
    private ChannelSelectorService channelSelectorService;

    public String translation(WsApiCodeEnum action, TtsRequest request, ApiAuthEntity auth) throws Exception {
        TtsChannelSelectorVO vo = channelSelectorService.ttsChannelSelector(request.getTo(), request.getTtsFormat());
        log.info("[TTS] -> 选举通道：{}",vo.getTranslator().name());
        return ttsFactory.route(TranslatorNameEnum.MICROSOFT).textToSpeech(action, request.getSid(), request.getText(), request.getSound(), vo, auth);
    }
}
