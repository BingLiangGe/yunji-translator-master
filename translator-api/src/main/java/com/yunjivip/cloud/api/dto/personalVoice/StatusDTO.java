package com.yunjivip.cloud.api.dto.personalVoice;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.api.constants.PersonalVoiceStatus;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 查询语音状态 DTO
 * <p>
 * Created by mike on 2025/05/22
 */
@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class StatusDTO {
    // 声音ID
    private String voiceId;
    // 主状态
    private MainStatus status;
    // 详细状态
    private PersonalVoiceStatus detailStatus;
    // 排队任务位置
    private Long taskIndex;

    public StatusDTO setDetailStatus(PersonalVoiceStatus detailStatus) {
        this.detailStatus = detailStatus;
        if (detailStatus != null) {
            switch (detailStatus) {
                case NOT_START:
                case READY:
                    this.status = MainStatus.NOT_START;
                    break;
                case SUCCESS:
                    this.status = MainStatus.SUCCESS;
                    break;
                case CLONE_FAILED:
                case TRAIN_FAILED:
                case FAILED:
                    this.status = MainStatus.FAILED;
                    break;
                default:
                    this.status = MainStatus.CLONING;
                    break;
            }
        }
        return this;
    }

    public enum MainStatus {
        NOT_START, // 未启动/排队中
        CLONING, // 克隆中
        FAILED, // 失败
        SUCCESS // 成功
    }
}
