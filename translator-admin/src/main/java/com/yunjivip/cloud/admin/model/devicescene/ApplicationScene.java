package com.yunjivip.cloud.admin.model.devicescene;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 应用场景实体
 * 对应表：t_application_scene
 * 记录系统中所有应用场景（如前台、默认等）的基础信息
 */
@Data
@TableName("t_application_scene")
public class ApplicationScene {
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 场景唯一编码（如"default", "front"）
     */
    private String sceneCode;

    /**
     * 场景名称（如“前台”）
     */
    private String sceneName;

    /**
     * 场景描述
     */
    private String description;

    /**
     * 状态：1=启用，0=禁用
     */
    private Integer status;

    /**
     * 排序，值越小越靠前
     */
    private Integer sortOrder;

    /**
     * 是否默认场景：1=默认，0=非默认
     */
    private Integer isDefault;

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
