package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/25 18:54
 */
@Data
public class CloudTextTranslationDelVO implements Serializable {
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

    /**
     * 目标文件地址
     */
    private String toFileUrl;

    /**
     * 目标文件大小：byte
     */
    private Long toFileSize;
}
