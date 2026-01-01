package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.AtsResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Ats请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-19 20:19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AtsRequest extends BaseRequest {
    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * asr的格式
     */
    private String ttsFormat;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 源语言id
     */
    private Integer to;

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
    private Integer detectMode = 1;

    /**
     * 声音：0:系统默认 1:女声音 2:男声 3:自定义声音
     */
    private Integer sound = 0;

    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public AtsResponse toResponse(String sid) {
        this.setSid(sid);
        return AtsResponse.init(this.getSeq(), sid);
    }
}
