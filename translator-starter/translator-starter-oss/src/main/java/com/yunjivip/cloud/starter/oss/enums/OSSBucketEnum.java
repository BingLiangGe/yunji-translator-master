package com.yunjivip.cloud.starter.oss.enums;

import com.yunjivip.cloud.core.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Title: OSS仓库名称
 * @Author: X-TAN
 * @Date: 2020/6/1 13:36
 */
@Getter
@AllArgsConstructor
public enum OSSBucketEnum {

    YJ_SPEECH("yunji-speech"),
    YJ_SPEECH_HK("yunji-speech-hk");

    private final String name;

    public static OSSBucketEnum getByName(String name) {
        for (OSSBucketEnum bucketEnum : OSSBucketEnum.values()) {
            if (bucketEnum.getName().equalsIgnoreCase(name)) {
                return bucketEnum;
            }
        }
        return YJ_SPEECH;
    }
}
