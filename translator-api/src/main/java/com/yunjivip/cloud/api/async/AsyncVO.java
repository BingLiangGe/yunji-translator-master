package com.yunjivip.cloud.api.async;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 录音转写
 * @author cyr
 * @date 2021/7/20
 */
@Data
@Builder
public class AsyncVO {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * 目标语言
     */
    private Integer toId;

    /**
     * asr的格式
     */
    private String asrFormat;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 分片文件集合
     */
    private List<RecordingToTextVO> recordingToTextVOS;
}