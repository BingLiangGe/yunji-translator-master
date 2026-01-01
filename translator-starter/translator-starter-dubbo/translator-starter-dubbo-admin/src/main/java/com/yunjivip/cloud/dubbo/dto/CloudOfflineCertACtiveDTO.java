package com.yunjivip.cloud.dubbo.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author John
 * @since 2021/11/25 13:58
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CloudOfflineCertACtiveDTO implements Serializable {

    private String tag;

    private Long appId;

    private String cert;

    private String sign;

    private Long timestamp;

    public void setCert(String cert) {
        this.cert = cert;
        this.sign = cert;
    }
}

