package com.yunjivip.cloud.admin.model.devicescene;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 便捷语内容行实体
 * 对应表：t_quick_phrase_line
 * 存储便捷语的具体内容行（每一条独立显示/编辑）
 */
@Data
@TableName("t_quick_phrase_line")
public class QuickPhraseLine {
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 便捷语ID（关联 t_quick_phrase.id）
     */
    private Long phraseId;

    /**
     * 行序号（从1开始）
     */
    private Integer seq;

    /**
     * 单行文本内容
     */
    private String content;

    /**
     * 状态：1=启用，0=禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    private String createUser;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 修改人
     */
    private String updateUser;


    /**
     * 渠道ID
     */
    private Long regionId;

    /**
     * 渠道名称
     */
    private String regionName;
}
