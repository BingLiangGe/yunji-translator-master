package com.yunjivip.cloud.ws.gateway.model.request;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.VTResponse;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * ASR请求参数
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:19
 */
@Getter
@Setter
@ToString
public class VTRequest extends BaseRequest {
    /**
     * 语音格式
     */
    private String asrFormat;
    /**
     * tts的格式
     */
    private String ttsFormat = "mp3";

    private Integer from;

    private Integer to;

    private String flag;
    /**
     * vt连接开始时间
     */
    private Long startTime;
    /**
     * 上一次重置统计时间戳
     */
    private volatile Long lastTime;
    /**
     * 累计耗时/毫秒
     */
    private volatile Long costTime;
    /**
     * vt业务类型 MEETING-视频会议，SIMULTANEOUS_INTERPRETATION-同声传译
     */
    private String vtBusinessType;
    /**
     * 会议id，同声传译id/业务id
     */
    private String businessId;

    private Integer mockType = 0;

    /**
     * 声音：0:系统默认 1:女声音 2:男声 3:自定义声音
     */
    private Integer sound = 0;
    /**
     * 翻译渠道
     */
    private TranslatorNameEnum translator;
    /**
     * 是否开启tts 0: 关闭 1：开启
     */
    private Integer ttsEnable = 0;
    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public VTResponse toResponse(String seq) {
        return VTResponse.init(seq, null, this.from, this.to);
    }

    public String getVtBusinessType() {
        return StrUtil.blankToDefault(vtBusinessType, businessType);
    }

    @Override
    public String getBusinessType() {
        return StrUtil.blankToDefault(businessType, vtBusinessType);
    }
}
