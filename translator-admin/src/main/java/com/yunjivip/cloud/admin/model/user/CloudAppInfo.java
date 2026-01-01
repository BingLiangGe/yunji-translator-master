package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Data
@TableName(value = "cloud_app_info")
public class CloudAppInfo implements Serializable {

    @TableId(value = "id",type = IdType.INPUT)
    private Long id;

    /**
     * 应用名称
     */
    @TableField(value = "app_name")
    private String appName;

    /**
     * 应用描述
     */
    @TableField(value = "app_desc")
    private String appDesc;

    /**
     * 应用API Key
     */
    @TableField(value = "api_key")
    private String apiKey;

    /**
     * 应用API Secret Key
     */
    @TableField(value = "api_secret_key")
    private String apiSecretKey;
    /**
     * 支持状态：0在线  1离线
     */
    @TableField(value = "support_status")
    private Integer supportStatus;
    /**
     * 支持颁发离线证书的数量
     */
    @TableField(value = "support_cert_num")
    private Integer supportCertNum;

    /**
     * 过期时间
     */
    @TableField(value = "expire_time")
    private LocalDateTime expireTime;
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
    @TableLogic(delval = "1")
    @TableField(value = "delete_flag")
    private Integer deleteFlag = 0;

}
