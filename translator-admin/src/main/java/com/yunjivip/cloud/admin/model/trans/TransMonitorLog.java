package com.yunjivip.cloud.admin.model.trans;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/28
 */
@Data
@TableName(value = "trans_monitor_log")
public class TransMonitorLog {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备号
     */
    @TableField(value = "tag")
    private String tag;

    /**
     * 请求的唯一标识：seq
     */
    @TableField(value = "seq")
    private String seq;

    /**
     * 请求操作：ATS、ASR、TT、TTS等
     */
    @TableField(value = "action")
    private String action;

    /**
     * 源语言ID
     */
    @TableField(value = "from_id")
    private Integer fromId;

    /**
     * 目标语言ID
     */
    @TableField(value = "to_id")
    private Integer toId;

    /**
     * 选举通道信息
     */
    @TableField(value = "channels")
    private String channels;

    /**
     * asr 响应
     */
    @TableField(value = "asr_response")
    private String asrResponse;

    /**
     * asr 耗时
     */
    @TableField(value = "asr_consume_time")
    private Long asrConsumeTime;

    /**
     * tt响应
     */
    @TableField(value = "tt_response")
    private String ttResponse;

    /**
     * tt耗时
     */
    @TableField(value = "tt_consume_time")
    private Long ttConsumeTime;

    /**
     * tts响应
     */
    @TableField(value = "tts_response")
    private String ttsResponse;

    /**
     * tts耗时
     */
    @TableField(value = "tts_consume_time")
    private Long ttsConsumeTime;

    /**
     * 错误信息
     */
    @TableField(value = "message")
    private String message;

    /**
     * 执行状态：0 初始、1成功、-1失败
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 记录创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

}
