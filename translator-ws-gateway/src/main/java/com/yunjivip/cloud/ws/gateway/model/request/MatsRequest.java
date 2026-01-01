package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.MatsResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * MATS 请求体
 *
 * @author snh
 * @date 2022-04-19
 * @desc todo M merger  A asr  T tt  S tts -> 合并的对话翻译
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MatsRequest extends BaseRequest {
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
     * 动作标记
     */
    private String flag;

    /**
     * 是否自动 0: 不自动 1:自动
     **/
    private Integer auto;

    /**
     * 合并ID 最终合并数据集的时候使用
     */
    private String mergerId;

    /**
     * 消息时间戳用于标记消息的先后顺序
     */
    private Long timestamp;

    /**
     * 是否为最后一条消息
     */
    private Boolean lastFlag = false;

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
     * 声音：0:系统默认 1:女声音 2:男声
     */
    private Integer sound = 0;

    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public MatsResponse toResponse(String sid, String mergerId) {
        this.setSid(sid);
        return MatsResponse.init(this.getSeq(), sid, mergerId);
    }
}
