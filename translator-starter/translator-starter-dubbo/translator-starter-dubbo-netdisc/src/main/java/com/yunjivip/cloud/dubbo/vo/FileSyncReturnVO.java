package com.yunjivip.cloud.dubbo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 文件同步后返回的
 * @Author: PX
 * @Date: 2021/9/24 18:36
 */
@Data
@Builder
public class FileSyncReturnVO implements Serializable {
    /**
     * 返回状态成功 true, 失败：false
     */
    private Boolean result;
    /**
     * 功能同步记录id
     */
    private Long id;
    /**
     * 网盘文件同步记录id
     */
    private Long syncId;
}
