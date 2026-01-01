package com.yunjivip.cloud.admin.model.device;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * <p>
 * 设备表
 * </p>
 *
 * @author X-TAN
 * @since 2024-09-10
 */
@Getter
@Setter
@TableName("t_device")
@Builder
public class Device {

    /**
     * 设备自增主键，long类型
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 设备唯一标志
     */
    private String tag;

    /**
     * 设备类型id
     */
    private Integer deviceTypeId;

    /**
     * 渠道id
     */
    private Integer regionId;

    /**
     * 设备批号
     */
    private String lotCode;

    /**
     * 特殊值
     */
    private String signCode;

    /**
     * 设备激活状态
     */
    private Boolean activeStatus;

    /**
     * 设备入库时间
     */
    private LocalDateTime loginDate;

    /**
     * 设备描述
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

    /**
     * 激活秘钥
     */
    private String secretKey;

    /**
     * 设备激活时间
     */
    private LocalDateTime activityTime;

    /**
     * 删除标志，默认0
     */
    private Integer deleteFlag;

    /**
     * 配置json
     */
    private String configJson;

    public JSONObject getConfigJsonObject() {
        return Optional.ofNullable(configJson).map(JSON::parseObject).orElseGet(JSONObject::new);
    }
}
