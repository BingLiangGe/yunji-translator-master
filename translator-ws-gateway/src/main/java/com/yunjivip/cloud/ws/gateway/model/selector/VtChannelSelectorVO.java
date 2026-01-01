package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import lombok.Data;

import java.io.Serializable;
import java.text.Format;
import java.util.Optional;

/**
 * VT选择通道结果
 *
 * @author: X-TAN
 * @date: 2021-05-11 22:00
 */
@Data
public class VtChannelSelectorVO extends AsrBaseVO implements Serializable {

    private AudioFormatEnum voiceFormat;

    private TranslatorNameEnum translator;

    private TransLangSupportVO vtFrom;

    private TransLangSupportVO vtTo;

    private TransLangSupportVO ttFrom;

    private TransLangSupportVO ttTo;

    private TtsChannelSelectorVO tts;

    @Override
    public AudioFormatEnum getFormat() {
        return Optional.ofNullable(voiceFormat).orElse(format);
    }
}
