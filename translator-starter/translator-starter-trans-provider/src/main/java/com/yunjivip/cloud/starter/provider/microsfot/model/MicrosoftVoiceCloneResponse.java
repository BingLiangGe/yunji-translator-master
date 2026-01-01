package com.yunjivip.cloud.starter.provider.microsfot.model;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 微软声音克隆结果
 * <p>
 * Created by mike on 2025/05/26
 */
@Data
@Accessors(chain = true)
public class MicrosoftVoiceCloneResponse {
    /**
     * 声音ID
     */
    private String voiceId;
    /**
     * 训练状态
     */
    private String status;
    /**
     * tts 说话人ID，仅训练成功返回
     */
    private String speakerProfileId;
    /**
     * 错误信息
     */
    private String errorMsg;

    /**
     * 是否为成功状态
     */
    public boolean isSuccess() {
        return "Succeeded".equals(status) && speakerProfileId != null;
    }
}
