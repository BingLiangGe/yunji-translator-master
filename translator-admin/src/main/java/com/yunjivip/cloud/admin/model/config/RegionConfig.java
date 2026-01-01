package com.yunjivip.cloud.admin.model.config;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.io.Serializable;

/**
 * 渠道配置
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see Serializable
 */
@Data
@TableName("t_region_config")
public class RegionConfig implements Serializable {

    /**
     * 渠道ID
     */
    @TableId(type = IdType.INPUT)
    private Integer regionId;
    /**
     * 配置json
     */
    private String configJson;
    /**
     * 是否启用
     */
    private boolean enabled;

    @JsonIgnore
    public JSONObject toJson() {
        if (StrUtil.isBlank(configJson)) {
            return new JSONObject();
        }
        return JSON.parseObject(configJson);
    }
}
