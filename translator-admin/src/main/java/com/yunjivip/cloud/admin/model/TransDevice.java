package com.yunjivip.cloud.admin.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.io.Serializable;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/23 9:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "t_device")
public class TransDevice implements Serializable {

    @Id
    private Long id;
    /**
     * 设备唯一标志
     */
    @TableField(value = "tag")
    private String tag;
    /**
     * 设备类型id
     */
    @TableField(value = "device_type_id")
    private Integer deviceTypeId;
    /**
     * 渠道id
     */
    @TableField(value = "region_id")
    private Integer regionId;
    /**
     * 设备批号
     */
    @TableField(value = "lot_code")
    private String lotCode;
    /**
     * 特殊值
     */
    @TableField(value = "sign_code")
    private String signCode;
    /**
     *
     */
    @TableField(value = "active_status")
    private Integer activeStatus;
    /**
     * 设备描述
     */
    @TableField(value = "remark")
    private String remark;
}
