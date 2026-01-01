package com.yunjivip.cloud.core.config;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@EnableConfigurationProperties(OssProperties.class)
public class OssConfig {

    @Bean
    public OSS ossClient(OssProperties p) {
        if (!StringUtils.hasText(p.getEndpoint())
                || !StringUtils.hasText(p.getAccessKeyId())
                || !StringUtils.hasText(p.getAccessKeySecret())) {
            throw new IllegalStateException("aliyun.oss 配置缺失：endpoint/accessKeyId/accessKeySecret");
        }
        return new OSSClientBuilder().build(p.getEndpoint(), p.getAccessKeyId(), p.getAccessKeySecret());
    }
}
