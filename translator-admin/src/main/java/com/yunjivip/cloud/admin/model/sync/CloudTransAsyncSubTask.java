package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.*;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * 录音转写子任务
 * @author cyr
 * @date 2021/8/10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@TableName("cloud_trans_async_sub_task")
public class CloudTransAsyncSubTask implements Serializable {
    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private Long id;

    /**
     * 上级任务id
     */
    @TableField(value = "task_id")
    private Long taskId;

    /**
     * 音频地址
     */
    @TableField(value = "file_url")
    private String fileUrl;

    /**
     * 文件大小（byte）
     */
    @TableField(value = "file_size")
    private Long fileSize;

    /**
     * 语言id
     */
    @TableField(value = "lang_id")
    private Long langId;

    /**
     * 文件名
     */
    @TableField(value = "name")
    private String name;

    /**
     * 是否为转写得到的源文本 0-false 1-true
     */
    @TableField(value = "is_transfer_txt")
    private Boolean isTransferTxt;

    /**
     * 目标语言ID
     */
    @TableField(value = "to_id")
    private Long toId;

    /**
     * 源语言ID
     */
    @TableField(value = "from_id")
    private Long fromId;

    /**
     * 客户端使用的标识
     */
    @TableField(value = "identifier")
    private String identifier;

    /**
     * 转写状态：-1-转写失败，1-创建成功，2-上传中，3-转写中，4-转写完成
     */
    @TableField(value = "status")
    private Integer status;

    /**
     * 同步时间
     */
    @TableField(value = "add_time")
    private LocalDateTime addTime;

    /**
     * 文件创建时间
     */
    @TableField(value = "create_time")
    private Timestamp createTime;

    /**
     * 客户端本地时间
     */
    @TableField(value = "local_time")
    private String localTime;

    /**
     * 网盘文件同步表的id
     */
    @TableField(value = "sync_id")
    private Long syncId;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
}