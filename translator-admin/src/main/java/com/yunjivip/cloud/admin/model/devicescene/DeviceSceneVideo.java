package com.yunjivip.cloud.admin.model.devicescene;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 应用场景视频实体
 * 对应表：t_device_scene_video
 * 存储每个场景的视频资源
 */
@Data
@TableName("t_device_scene_video")
public class DeviceSceneVideo {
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
     * 视频标题
     */
    private String title;

    /**
     * 视频 URL 列表（多个用英文逗号分隔）
     */
    private String videoUrls;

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
