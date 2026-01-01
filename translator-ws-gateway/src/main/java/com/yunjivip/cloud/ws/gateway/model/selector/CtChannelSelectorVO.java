package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * Ct渠道选择对象
 * <p>
 * Created by mike on 2025/04/26
 *
 * @see Serializable
 */
@Data
public class CtChannelSelectorVO extends AsrBaseVO implements Serializable {

    private TranslatorNameEnum translator;

    private TransLangSupportVO from;

    private Map<Integer, String> langMap;
}
