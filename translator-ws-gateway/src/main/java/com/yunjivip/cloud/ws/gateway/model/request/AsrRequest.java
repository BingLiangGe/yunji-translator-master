package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * ASR请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AsrRequest extends BaseRequest {
    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 动作标记
     */
    private String flag;

    /**
     * 是否自动 0: 不自动 1:自动
     **/
    private Integer auto;

    /**
     * 是否开启动态修正
     */
    @Deprecated
    private Boolean dc = false;

    /**
     * 是否使用流式返回：0不开启, 1开启
     */
    private Integer flow;

    /**
     * ASR识别模式：1单次识别 2连续识别 3对话转录
     */
    private Integer detectMode;

    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public AsrResponse toResponse(String sid, TranslatorNameEnum translator) {
        this.setSid(sid);
        return AsrResponse.init(this.getSeq(), sid, this.from, translator);
    }
}
