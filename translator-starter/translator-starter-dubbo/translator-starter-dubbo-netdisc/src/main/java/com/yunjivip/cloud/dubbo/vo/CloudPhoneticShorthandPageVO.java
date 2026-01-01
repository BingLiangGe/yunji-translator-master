package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @Description: 分页查询用户语音速记列表
 * @Author: PX
 * @Date: 2021/9/25 14:36
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudPhoneticShorthandPageVO implements Serializable {
    /**
     * 语音速记记录id
     */
    private Long id;

    /**
     * 语言id
     */
    private Long langId;

    /**
     * 文件名称
     */
    private String name;

    /**
     * 文件大小
     */
    private Long fileSize;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 音频地址
     */
    private String voiceFileUrl;

    /**
     * 目标文件大小
     */
    private Long toFileSize;

    /**
     * 音频地址
     */
    private String fileDesc;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;

    /**
     * 时长 秒
     */
    private Integer time;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp createTime;

    /**
     * 同步时间
     */
    private LocalDateTime addTime;

    /**
     * 客户端标识
     */
    private String identifier;

    /**
     * 用户ID
     */
    private String userId;

    /**
     * appid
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
