package com.yunjivip.cloud.admin.model.devicescene;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 设备场景映射实体
 * 对应表：t_device_scene_map
 * 用于映射每台设备和其快捷语、视频、轮播图的场景ID
 */
@Data
@TableName("t_device_scene_map")
public class DeviceSceneMap {
    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 设备标签（唯一标识一台设备）
     */
    private String deviceTag;

    /**
     * 便捷语场景ID（关联 t_application_scene.id）
     */
    private Long quickSceneId;

    /**
     * 视频场景ID（关联 t_application_scene.id）
     */
    private Long videoSceneId;

    /**
     * 轮播图场景ID（关联 t_application_scene.id）
     */
    private Long bannerSceneId;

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
