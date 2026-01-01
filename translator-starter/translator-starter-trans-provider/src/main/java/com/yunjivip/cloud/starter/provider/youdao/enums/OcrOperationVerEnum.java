package com.yunjivip.cloud.starter.provider.youdao.enums;

import lombok.Getter;

/**
 * ocr操作版本枚举
 *
 * @author cheng
 */
public enum OcrOperationVerEnum {

    /**
     * v1 默认操作，仅有基本文本和语言描述
     */
    V1("v1"),
    /**
     * v2 基本操作，仅有文本、语言和基本的描框
     */
    V2("v2"),
    /**
     * v3 完整描框版本
     */
    V3("v3");

    @Getter
    private final String ver;

    OcrOperationVerEnum(String ver) {
        this.ver = ver;
    }

    public static OcrOperationVerEnum getOcrOperationVerEnum(String ver) {
        for (OcrOperationVerEnum value : OcrOperationVerEnum.values()) {
            if (value.getVer().equals(ver)) {
                return value;
            }
        }
        return V1;
    }

}
