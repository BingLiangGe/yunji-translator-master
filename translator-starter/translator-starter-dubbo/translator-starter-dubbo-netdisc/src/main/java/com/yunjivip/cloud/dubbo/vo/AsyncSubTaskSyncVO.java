package com.yunjivip.cloud.dubbo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 同步录音转写子任务文件后返回
 * @Author: PX
 * @Date: 2021/9/26 16:38
 */
@Data
@Builder
public class AsyncSubTaskSyncVO implements Serializable {
    /**
     * 同步录音转写子任务记录id
     */
    private Long id;

    /**
     * 网盘文件同步记录id
     */
    private Long syncId;
}
