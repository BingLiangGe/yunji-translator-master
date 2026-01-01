package com.yunjivip.cloud.api.dto.personalVoice;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.api.constants.PersonalVoiceStatus;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

/**
 * 查询语音响应 DTO
 * <p>
 * Created by mike on 2025/05/22
 */
@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class QueryVoiceVO {
    // 设备号
    private String deviceTag;
    // 语音ID
    private String voiceId;
    // 是否启用
    private Boolean enabled;
    // 语音名
    private String voiceName;
    // 语言ID
    private Integer langId;
    // 源声音文字
    private String voiceText;
    // 源声音链接地址
    private String voiceUrl;
    // 时长/秒
    private Integer duration;
    // 主状态
    private StatusDTO.MainStatus status;
    // 详细状态
    private PersonalVoiceStatus detailStatus;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;

    public boolean isAvailable() {
        return detailStatus == PersonalVoiceStatus.SUCCESS;
    }
}
