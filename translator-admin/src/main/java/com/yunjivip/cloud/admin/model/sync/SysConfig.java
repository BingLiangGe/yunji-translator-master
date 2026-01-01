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
 * @Description: 系统参数字典表
 * @Author: PX
 * @Date: 2021/9/18 16:51
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "sys_config")
public class SysConfig implements Serializable {
    /**
     * 主键id
     */
    @Id
    private Long id;
    /**
     * 参数类型
     */
    @TableField(value = "param_type")
    private String paramType;
    /**
     * 参数key键
     */
    @TableField(value = "param_key")
    private String paramKey;
    /**
     * 参数value值
     */
    @TableField(value = "param_value")
    private String paramValue;
    /**
     * 参数说明
     */
    @TableField(value = "description")
    private String description;
}
