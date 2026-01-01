package com.yunjivip.cloud.starter.oss;

import com.yunjivip.cloud.core.config.OssConfig;
import org.springframework.context.annotation.Bean;

/**
 * OssClientConfig OSS 客户端配置
 * <p>
 * Created by mike on 2025/06/26
 */
public class OssClientConfig {

    @Bean(destroyMethod = "shutDown")
    public OSSClient ossClient(OssConfig ossConfig) {
        return OSSClient.builder(ossConfig);
    }
}
