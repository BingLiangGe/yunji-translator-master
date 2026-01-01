package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.AtResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;


/**
 * At请求参数
 * <p>
 * Created by mike on 2025/03/21
 *
 * @see BaseRequest
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class AtRequest extends BaseRequest {
    /**
     * asr的格式
     */
    private String asrFormat;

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
    private Integer detectMode;

    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public AtResponse toResponse(String sid) {
        this.setSid(sid);
        return AtResponse.init(this.getSeq(), sid);
    }
}
