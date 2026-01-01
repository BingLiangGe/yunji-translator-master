package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CloudTransFileSyncPageVO implements Serializable {
    /**
     * 同步记录id
     */
    private Long id;

    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    private Integer model;

    /**
     * 文件名
     */
    private String name;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 源语言ID
     */
    private Long fromId;

    /**
     * 目标语言ID
     */
    private Long toId;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;

    /**
     * 文件大小：byte
     */
    private Long fileSize;

    /**
     * 文件创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp createTime;

    /**
     * 同步时间
     */
    private LocalDateTime addTime;

    /**
     * 三方用户唯一标识
     */
    private String userId;

    /**
     * appid 来源
     */
    private Long appId;

    /**
     * App名称
     */
    private String appName;

    /**
     * 设备唯一标识
     */
    private String deviceTag;

    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 备用参数字段
     */
    private String spare;

    /**
     * 附加参数字段
     */
    private String attach;
}
