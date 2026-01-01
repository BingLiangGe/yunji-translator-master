package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 删除导出翻译同步记录
 * @Author: PX
 * @Date: 2021/9/26 11:33
 */
@Data
public class CloudTransFileSyncDelVO implements Serializable {

    /**
     * 同声传译记录id
     */
    private Long id;
    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    private Integer model;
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
