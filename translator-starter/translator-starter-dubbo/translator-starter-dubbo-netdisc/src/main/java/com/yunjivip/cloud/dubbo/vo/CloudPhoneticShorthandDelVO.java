package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 删除语音速记/批量删除
 * @Author: PX
 * @Date: 2021/9/25 14:16
 */
@Data
public class CloudPhoneticShorthandDelVO implements Serializable {
    /**
     * 语音速记记录id
     */
    private Long id;
    /**
     *  语音速记文件名称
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
     * 音频地址
     */
    private String voiceFileUrl;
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
