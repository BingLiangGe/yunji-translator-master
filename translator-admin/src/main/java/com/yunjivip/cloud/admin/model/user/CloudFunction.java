package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Builder
@Data
@TableName(value = "cloud_function")
public class CloudFunction implements Serializable {

    @TableId(value = "id",type= IdType.AUTO)
    private Long id;

    /**
     * 功能代码：ASR/TT/TTS/ATS
     */
    @TableField(value = "func_code")
    private String funcCode;

    /**
     * 功能名称：语音识别/文本翻译/语音合成/对话翻译
     */
    @TableField(value = "func_name")
    private String funcName;

    /**
     * 功能使用费用
     */
    @TableField(value = "func_charge")
    private BigDecimal funcCharge;

    /**
     * 收取费用参考：暂定 1 字节   2分钟  3 次
     */
    @TableField(value = "func_charge_reference")
    private Integer funcChargeReference;

    /**
     * 功能描述
     */
    @TableField(value = "func_desc")
    private String funcDesc;

    /**
     * 是否启用功能：0不启用  1启用
     */
    @TableField(value = "enabled")
    private Integer enabled;

    /**
     * 备注
     */
    @TableField(value = "remarks")
    private String remarks;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 创建人
     */
    @TableField(value = "create_user")
    private String createUser;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 更新人
     */
    @TableField(value = "update_user")
    private String updateUser;

    /**
     * 软删除标记
     */
    @TableField(value = "delete_flag")
    private Integer deleteFlag;



}


