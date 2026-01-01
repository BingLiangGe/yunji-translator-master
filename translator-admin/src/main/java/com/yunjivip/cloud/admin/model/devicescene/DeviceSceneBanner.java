package com.yunjivip.cloud.admin.model.devicescene;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 应用场景轮播图实体
 * 对应表：t_device_scene_banner
 * 存储每个场景的轮播图片资源
 */
@Data
@TableName("t_device_scene_banner")
public class DeviceSceneBanner {
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 应用场景ID（关联 t_application_scene.id）
     */
    private Long sceneId;

    /**
     * 轮播图标题
     */
    private String title;

    /**
     * 轮播图片 URL 列表（多个用英文逗号分隔）
     */
    private String imageUrls;

    /**
     * 状态：1=已启用，0=未启用
     */
    private Integer status;

    /**
     * 是否默认：1=默认，0=非默认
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
