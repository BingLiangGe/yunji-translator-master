package com.yunjivip.cloud.ws.gateway.model.selector;

import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import lombok.Getter;
import lombok.Setter;

import java.util.Optional;

/**
 * Asr基础参数
 * <p>
 * Created by mike on 2025/07/03
 */
@Getter
@Setter
public abstract class AsrBaseVO {

    protected AudioFormatEnum format; // 音频格式

    protected AsrExtraParams extraParams; // ASR扩展参数

    public AsrExtraParams getExtraParams() {
        return Optional.ofNullable(extraParams).orElseGet(AsrExtraParams::new);
    }
}
