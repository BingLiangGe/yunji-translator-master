package com.yunjivip.cloud.admin.model.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author John
 * @since 2021/11/25 10:11
 */
@Data
@TableName(value = "cloud_offline_cert_active")
public class CloudOfflineCertActive implements Serializable {
    /**
     * ID
     */
    @TableId(value = "id",type = IdType.INPUT)
    private Long id;
    /**
     * 编号
     */
    @TableField(value = "tag")
    private String tag;
    /**
     * 应用id
     */
    @TableField(value = "appid")
    private Long appid;
    /**
     * 证书
     */
    @TableField(value = "cert")
    private String cert;
    /**
     * 生成证书时间戳
     */
    @TableField
    private Long timestamp;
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
     * 修改时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;
    /**
     * 修改人
     */
    @TableField(value = "update_user")
    private String updateUser;
    /**
     * 乐观锁版本号
     */
    @Version
    private Integer version = 1;

}
