package com.yunjivip.cloud.core.model;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * 设备信息
 * <p>
 * Created by mike on 2025/04/24
 *
 * @see Serializable
 */
@Data
public class DeviceVo implements Serializable {

    /**
     * 设备自增主键，long类型
     */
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
     * 0不可用，1可用
     */
    private Boolean canUse;

    /**
     * 配置json
     */
    private String configJson;

    /**
     * 是否激活可用
     */
    public boolean isActiveUse() {
        return activeStatus == Boolean.TRUE && canUse == Boolean.TRUE;
    }

    public JSONObject getConfigJsonObject() {
        return Optional.ofNullable(configJson).map(JSON::parseObject).orElseGet(JSONObject::new);
    }
}
