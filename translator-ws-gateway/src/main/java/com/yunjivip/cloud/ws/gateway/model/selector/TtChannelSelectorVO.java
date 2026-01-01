package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;

/**
 * TT选择通道结果
 *
 * @author: X-TAN
 * @date: 2021-05-11 22:00
 */
@Data
public class TtChannelSelectorVO implements Serializable {

    private TranslatorNameEnum translator;

    private TransLangSupportVO from;

    private TransLangSupportVO to;
}
