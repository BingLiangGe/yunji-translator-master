package com.yunjivip.cloud.api.async;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author cyr
 * @date 2021/7/19
 */
@Data
@Builder
public class RecordingToTextVO implements Serializable {
    /**
     * 分段音频名称
     */
    private String name;

    /**
     * 分段音频内容
     */
    private byte[] aByte;

}