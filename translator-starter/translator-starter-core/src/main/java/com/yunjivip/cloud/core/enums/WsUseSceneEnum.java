package com.yunjivip.cloud.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * ws的使用场景
 *
 * @author: X-TAN
 * @date: 2024-09-17
 */
@Getter
@AllArgsConstructor
public enum WsUseSceneEnum {

    WEB("WEB", "网页版本"),
    NO_KICK("NO_KICK", "不踢人版本"),
    ;

    private final String code;

    private final String desc;

    public boolean eq(String code) {
        return this.code.equals(code);
    }

    public static WsUseSceneEnum find(String code){
        return Arrays.stream(WsUseSceneEnum.values()).filter(it -> it.getCode().equals(code)).findFirst().orElse(null);
    }

}
