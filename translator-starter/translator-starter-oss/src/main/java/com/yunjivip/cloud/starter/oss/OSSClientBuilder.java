package com.yunjivip.cloud.starter.oss;

import com.yunjivip.cloud.core.config.OssConfig;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;

public class OSSClientBuilder {
    /**
     * 连接参数
     */
    private final OssConfig config;

    protected OSSClientBuilder() {
        this(new OssConfig());
    }

    protected OSSClientBuilder(OssConfig config) {
        this.config = config;
    }

    public OSSClientBuilder endpoint(String endpoint) {
        config.setEndpoint(endpoint);
        return this;
    }

    public OSSClientBuilder accessKeyId(String accessKeyId) {
        config.setAccessKeyId(accessKeyId);
        return this;
    }

    public OSSClientBuilder accessKeySecret(String accessKeySecret) {
        config.setAccessKeySecret(accessKeySecret);
        return this;
    }

    public OSSClientBuilder bucket(OSSBucketEnum bucketEnum) {
        config.setBucket(bucketEnum.getName());
        return this;
    }

    public OSSClientBuilder bucket(String bucketName) {
        config.setBucket(bucketName);
        return this;
    }

    public OSSClient build() {
        return new OSSClient(config);
    }
}
