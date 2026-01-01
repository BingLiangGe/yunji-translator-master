package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 分页查询拍照翻译返回
 * @author cyr
 * @date 2021/8/10
 */
@Data
public class CloudPhotoTransPageVO implements Serializable {
    /**
     * 拍照翻译记录id
     */
    private Long id;

    /**
     * 文件名
     */
    private String name;

    /**
     * 语言id
     */
    private Long langId;

    /**
     * 	目标语言id
     */
    private Long toLangId;

    /**
     * 文件大小（byte）
     */
    private Long fileSize;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * xml文件URL
     */
    private String xmlUrl;

    /**
     * xml文件大小（byte）
     */
    private Long xmlSize;

    /**
     * 客户端唯一标识
     */
    private String identifier;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;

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
     * 用户唯一标识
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