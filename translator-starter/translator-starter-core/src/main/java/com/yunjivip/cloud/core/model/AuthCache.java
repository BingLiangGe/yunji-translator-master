package com.yunjivip.cloud.core.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.core.enums.ApiVersionEnum;
import com.yunjivip.cloud.core.enums.WsUseSceneEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 认证缓存
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see Serializable
 */
@Getter
@Setter
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthCache implements Serializable {
    /**
     * 版本号
     */
    private ApiVersionEnum version;
    /**
     * 设备唯一标识
     */
    private String tag;
    /**
     * 渠道ID
     */
    private Integer regionId;
    /**
     * appId
     */
    private String appId;
    /**
     * 场景
     */
    private WsUseSceneEnum scene;
}
