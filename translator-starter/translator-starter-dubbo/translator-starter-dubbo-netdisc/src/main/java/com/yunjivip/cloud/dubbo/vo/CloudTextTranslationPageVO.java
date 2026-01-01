package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @Description: 分页查询用户文本翻译记录
 * @Author: PX
 * @Date: 2021/9/25 19:21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTextTranslationPageVO implements Serializable {
    /**
     * 文本翻译记录id
     */
    private Long id;

    /**
     * 文件名称
     */
    private String name;
    /**
     * 源语言id
     */
    private Long langId;

    /**
     * 文件大小byte
     */
    private Long fileSize;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;

    /**
     * 目标语言ID
     */
    private Long toLangId;

    /**
     * 目标语言文件大小 byte
     */
    private Long toFileSize;

    /**
     * 目标语言文件URL
     */
    private String toFileUrl;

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
     * 用户id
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
