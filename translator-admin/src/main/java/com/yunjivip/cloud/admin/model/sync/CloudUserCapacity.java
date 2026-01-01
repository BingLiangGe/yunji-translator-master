package com.yunjivip.cloud.admin.model.sync;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;

import java.io.Serializable;

/**
 * @Description: 用户网盘容量表
 * @Author: PX
 * @Date: 2021/9/18 15:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "cloud_user_capacity")
public class CloudUserCapacity implements Serializable {
    @Id
    private Long id;
    /**
     * 用户id
     */
    @TableField(value = "user_id")
    private String userId;

    /**
     * appid 来源
     */
    @TableField(value = "app_id")
    private Long appId;

    /**
     * 已用容量(单位byte)
     */
    @TableField(value = "have_used_capacity")
    private Long haveUsedCapacity;

    /**
     * 可用容量(单位byte)
     */
    @TableField(value = "usable_capacity")
    private Long usableCapacity;

    /**
     * 总容量(单位byte)
     */
    @TableField(value = "total_capacity")
    private Long totalCapacity;
}
