package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 同声传译删除对象
 * @Author: PX
 * @Date: 2021/9/23 15:48
 */
@Data
public class CloudSimultaneousInterpretationDelVO implements Serializable {
    /**
     * 同声传译记录id
     */
    private Long id;
    /**
     *  同声传译名称
     */
    private String name;
    /**
     * 文件URL
     */
    private String fileUrl;
    /**
     * 文件大小byte
     */
    private Long fileSize;
    /**
     * 三方用户唯一标识
     */
    private String userId;
    /**
     * appid
     */
    private Long appId;
    /**
     * 网盘文件同步表的id
     */
    private Long syncId;
}
