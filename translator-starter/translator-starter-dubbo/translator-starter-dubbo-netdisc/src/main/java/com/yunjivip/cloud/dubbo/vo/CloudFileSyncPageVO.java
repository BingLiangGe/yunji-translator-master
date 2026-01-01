package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/26 20:53
 */
@Data
public class CloudFileSyncPageVO implements Serializable {
    /**
     * 网盘文件同步记录id
     */
    private Long id;
    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    private Integer model;
    /**
     * 操作类型：1功能，2导出同步
     */
    private Integer type;
    /**
     * 文件名称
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
    private Long fromLangId;
    /**
     * 目标语言ID
     */
    private Long toLangId;
    /**
     * 文件大小byte
     */
    private Long fileSize;
    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;
    /**
     * 时长 秒
     */
    private Integer time;
    /**
     * xml文件地址
     */
    private String xmlUrl;
    /**
     * xml文件大小byte
     */
    private Long xmlSize;
    /**
     * 目标文件地址
     */
    private String toFileUrl;
    /**
     * 目标文件大小：byte
     */
    private Long toFileSize;
    /**
     * 文件创建时间
     */
    private LocalDateTime createTime;
    /**
     * 同步时间
     */
    private LocalDateTime addTime;
    /**
     * 用户id
     */
    private String userId;
    /**
     * 客户端标识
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
     * 同步时间的月份
     */
    private String month;
    /**
     * 上级任务id(录音转写)
     */
    private Long parentTaskId;
    /**
     * 切片文件地址(录音转写)
     */
    private String voiceUrl;
    /**
     * 客户端翻译记录ID(录音转写)
     */
    private String recordTransId;
    /**
     * 备用参数字段
     */
    private String spare;
    /**
     * 附加参数字段
     */
    private String attach;
    /**
     * 录音转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;
    /**
     * 子任务语言id(录音转写)
     */
    private Long langId;
}
