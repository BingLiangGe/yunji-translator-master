package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 对话翻译删除对象
 * @Author: PX
 * @Date: 2021/9/24 20:53
 */
@Data
public class CloudDialogueTranslateTaskDelVO implements Serializable {
    /**
     * 对话翻译记录id
     */
    private Long id;
    /**
     *  对话翻译文件名称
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
