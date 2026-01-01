package com.yunjivip.cloud.starter.oss.sts;

import lombok.Data;

import java.io.Serializable;

@Data
public class StsRequest implements Serializable {

    private String ossSecurityUrl;

    private String ossSecurityKeyId;

    private String ossSecurityAccessSecret;

    private String ossSecurityRoleArn;

    private String ossSecurityRoleSessionName;

    /**
     * 创建默认参数配置
     *
     * @return
     */
    public static StsRequest createDefault() {
        StsRequest stsConfig = new StsRequest();
        return stsConfig;
    }
}
