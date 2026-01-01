package com.yunjivip.cloud.admin.model.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * 激活设备
 * <p>
 * Created by mike on 2025/04/24
 */
@Getter
@Setter
@TableName("t_active_device")
@Builder
public class ActiveDevice {
    /**
     * 设备唯一识别标志
     */
    @TableId(type = IdType.INPUT)
    private String deviceTag;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 激活时间
     */
    private LocalDateTime activeTime;
    /**
     * 0不可用，1可用
     */
    private Boolean canUse;
    /**
     * 设备说明
     */
    private String remark;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;
}
