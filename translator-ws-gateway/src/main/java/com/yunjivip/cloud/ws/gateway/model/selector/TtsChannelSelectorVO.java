package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;

/**
 * TTS选择通道结果
 *
 * @author: X-TAN
 * @date: 2021-05-12 10:52
 */
@Data
public class TtsChannelSelectorVO implements Serializable {

    private TranslatorNameEnum translator;

    private TransLangSupportVO to;

    private AudioFormatEnum format;

    private String seq;

}
