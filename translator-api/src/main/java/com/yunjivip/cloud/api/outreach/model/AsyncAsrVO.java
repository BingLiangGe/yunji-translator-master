package com.yunjivip.cloud.api.outreach.model;

import lombok.Builder;
import lombok.Data;

/**
 * 录音转写
 * @author cyr
 * @date 2021/7/20
 */
@Data
@Builder
public class AsyncAsrVO {
    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 音频内容
     */
    private byte[] bytes;

    /**
     * 文件名
     */
    private String name;
}