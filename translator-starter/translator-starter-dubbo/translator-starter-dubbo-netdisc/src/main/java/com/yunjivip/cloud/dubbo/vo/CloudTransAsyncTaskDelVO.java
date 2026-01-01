package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 删除/批量删除用户录音转写记录
 * @Author: PX
 * @Date: 2021/9/26 18:44
 */
@Data
public class CloudTransAsyncTaskDelVO implements Serializable {
    /**
     * 拍照翻译记录id
     */
    private Long id;
    /**
     * 拍照翻译文件名称
     */
    private String name;
    /**
     * 文件URL
     */
    private String fileUrl;
    /**
     * 切片文件地址
     */
    private String voiceUrl;
    /**
     * 翻译源xml文件地址
     */
    private String xmlUrl;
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
