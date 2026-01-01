package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * @Description: 分页查询用户同声传译列表
 * @Author: PX
 * @Date: 2021/9/18 19:59
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudSimultaneousInterpretationPageVO implements Serializable {
    /**
     * 同声传译记录id
     */
    private Long id;

    /**
     * 同声传译名称
     */
    private String name;

    /**
     * 源语言ID
     */
    private Long langId;

    /**
     * 目标语言ID
     */
    private Long toLangId;

    /**
     * 文件URL
     */
    private String fileUrl;

    /**
     * 文件格式
     */
    private String format;

    /**
     * 文件大小byte
     */
    private Long fileSize;

    /**
     * 描述
     */
    private String fileDesc;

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
     * 三方用户唯一标识
     */
    private String userId;

    /**
     * 客户端唯一标识
     */
    private String identifier;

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
