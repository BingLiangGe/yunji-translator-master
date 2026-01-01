package com.yunjivip.cloud.dubbo.po.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CloudAppInfoPO implements Serializable {

    private Long id;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 应用描述
     */
    private String appDesc;

    /**
     * 应用API Key
     */
    private String apiKey;

    /**
     * 应用API Secret Key
     */
    private String apiSecretKey;

    /**
     * 支持颁发离线证书的数量
     */
    private Integer supportCertNum;

    /**
     * 授权过期时间
     */
    private LocalDateTime expireTime;


    /**
     * 软删除标记
     */
    private Integer deleteFlag;
}
