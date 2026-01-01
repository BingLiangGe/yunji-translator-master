package com.yunjivip.cloud.api.outreach.model;

import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;

/**
 * ASR选择通道结果
 *
 * @author: X-TAN
 * @date: 2021-05-12 10:52
 */
@Data
public class AsrChannelSelectorVO implements Serializable {

    private TranslatorNameEnum translator;

    private TransLangSupportVO from;

    private AudioFormatEnum format;

}
