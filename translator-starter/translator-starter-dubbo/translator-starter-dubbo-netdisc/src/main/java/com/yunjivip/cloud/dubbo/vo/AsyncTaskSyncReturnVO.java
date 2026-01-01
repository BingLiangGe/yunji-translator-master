package com.yunjivip.cloud.dubbo.vo;

import lombok.Builder;
import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 同步用户录音转写文件后返回
 * @Author: PX
 * @Date: 2021/9/26 16:34
 */
@Data
@Builder
public class AsyncTaskSyncReturnVO implements Serializable {
    /**
     * 返回状态成功 true, 失败：false
     */
    private Boolean result;
    /**
     * 录音转写同步记录id
     */
    private Long id;
    /**
     * 网盘文件同步记录id
     */
    private Long syncId;

    private List<AsyncSubTaskSyncVO> subTaskSyncVOS;
}
