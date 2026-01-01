package com.yunjivip.cloud.dubbo.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 分页查询录音转写
 * @author cyr
 * @date 2021/8/10
 */
@Data
public class CloudTransAsyncTaskPageVO implements Serializable {
    /**
     * 录音转写同步记录id
     */
    private Long id;

    /**
     * 文件名
     */
    private String name;

    /**
     * 音频地址
     */
    private String fileUrl;

    /**
     * 切片音频文件地址
     */
    private String voiceUrl;

    /**
     * 翻译源xml文件地址
     */
    private String xmlUrl;

    /**
     * 音频时长（秒）
     */
    private Integer time;

    /**
     * 文件大小（byte）
     */
    private Long fileSize;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;

    /**
     * 语言id
     */
    private Long langId;

    /**
     * 客户端翻译记录ID
     */
    private String recordTransId;

    /**
     * 客户端标识
     */
    private String identifier;

    /**
     * 该文件创建时间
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
     * 该录音当前状态 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;

    /**
     * 备用参数字段
     */
    private String spare;

    /**
     * 附加参数字段
     */
    private String attach;
}