package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Optional;

/**
 * ASR选择通道结果
 *
 * @author: X-TAN
 * @date: 2021-05-12 10:52
 */
@Data
public class AsrChannelSelectorVO extends AsrBaseVO implements Serializable {

    private TranslatorNameEnum translator;

    private TransLangSupportVO from;

    private TransLangSupportVO to;

    private Integer auto;
    @Deprecated
    private Boolean dc;

    private Integer flow; // 是否使用流式返回：0不开启, 1开启

    private Integer detectMode = 1; // ASR识别模式：1单次识别 2连续识别 3对话转录

    public Integer getFromLangId() {
        return from.getLangId();
    }

    public Integer getToLangId() {
        return Optional.ofNullable(to).map(TransLangSupportVO::getLangId).orElse(null);
    }
}
