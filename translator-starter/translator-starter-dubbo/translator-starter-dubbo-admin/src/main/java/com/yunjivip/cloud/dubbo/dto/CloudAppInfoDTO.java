package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author John
 * @since 2021/11/25 15:01
 */
@Data
public class CloudAppInfoDTO implements Serializable {
    /**
     * 应用名称
     */
    @NotBlank
    private String appName;
    /**
     * 应用描述
     */
    @NotBlank
    private String appDesc;
    /**
     * 应用图标
     */
    private String appIconUrl;
    /**
     * 是否支持在线 0 在线 1 离线
     */
    @NotNull
    @Range(min = 0, max = 1)
    private Integer supportStatus;
    /**
     * 离线证书颁发数量
     */
    private Integer supportCertNum;
    /**
     * 授权过期时间
     */
    private LocalDateTime expireTime;
}
