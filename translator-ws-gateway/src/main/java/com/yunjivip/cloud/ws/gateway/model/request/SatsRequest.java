package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import lombok.Data;

/**
 *
 *  流式ATS: ASR -> TT > TTS
 *
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Data
public class SatsRequest  extends BaseRequest{

    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * tts的格式
     */
    private String ttsFormat = "mp3";

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer to;

    /**
     * 是否语言检测 0: 不自动 1:自动
     **/
    private Integer auto;

    /**
     * 动作标记
     */
    private String flag;

    /**
     * 声音：0:系统默认 1:女声音 2:男声 3:自定义声音
     */
    private Integer sound = 0;

    /**
     * 是否开启tts 0: 关闭 1：开启
     */
    private Integer ttsEnable = 1;
    /**
     * 是否开启tt 0: 关闭 1：开启
     */
    private Integer ttEnable = 1;

    /**
     * 是否使用流式返回：0不开启, 1开启
     */
    private Integer flow = 1;

    /**
     * ASR识别模式：1单次识别 2连续识别 3对话转录
     */
    private Integer detectMode = 2;

    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public SatsResponse toResponse(String sid) {
        this.setSid(sid);
        return SatsResponse.init(this.getSeq(), sid);
    }
}
