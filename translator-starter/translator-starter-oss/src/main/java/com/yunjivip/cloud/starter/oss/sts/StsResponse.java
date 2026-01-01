package com.yunjivip.cloud.starter.oss.sts;

import lombok.Data;

import java.io.Serializable;

@Data
public class StsResponse implements Serializable {
    private String accessKeyId;

    private String accessKeySecret;

    private String securityToken;

    private String requestId;

    private String expiration;

    private String cdnUrl;

}
