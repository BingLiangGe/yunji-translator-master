package com.yunjivip.cloud.core.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;

/**
 * Api版本
 * <p>
 * Created by mike on 2025/04/23
 *
 * @see Enum
 */
@Getter
@RequiredArgsConstructor
public enum ApiVersionEnum {

    V3("3"),
    ;
    private final String version;

    @Override
    public String toString() {
        return version;
    }

    public static ApiVersionEnum get(String version) {
        return Arrays.stream(values())
                .filter(v -> v.getVersion().equals(version))
                .findFirst().orElse(null);
    }
}
