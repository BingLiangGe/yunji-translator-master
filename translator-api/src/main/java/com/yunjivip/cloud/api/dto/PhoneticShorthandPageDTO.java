package com.yunjivip.cloud.api.dto;

import lombok.Data;

/**
 * 添加语音速记分页请求实体
 *
 * @author: X-TAN
 * @date: 2021-06-30 15:33
 */
@Data
public class PhoneticShorthandPageDTO {

    /**
     * 页码
     */
    private Long pageNum;

    /**
     * 页大小
     */
    private Long pageSize;

    /**
     * 是否根据创建时间倒排
     */
    private Boolean orderByCreateTimeDesc;

    /**
     * 是否根据音频时长倒排
     */
    private Boolean orderByVoiceTimeDesc;

}
