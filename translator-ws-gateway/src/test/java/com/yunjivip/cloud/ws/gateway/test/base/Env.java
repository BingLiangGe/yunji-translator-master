package com.yunjivip.cloud.ws.gateway.test.base;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 环境定义
 * <p>
 * Created by mike on 2025/06/20
 *
 * @see Enum
 */
@Getter
@RequiredArgsConstructor
public enum Env {

    // 本地启动ws，使用开发环境
    local_dev("http://192.168.0.199:30330", "ws://localhost:30336"),
    // 本地启动ws，使用测试环境
    local_test("http://test.transadmin.szyunjizn.top", "ws://localhost:30336"),
    // 使用开发环境
    dev("http://192.168.0.199:30330", "ws://test.transadmin.szyunjizn.top/ws"),
    // 使用测试环境
    test("http://test.transadmin.szyunjizn.top", "ws://test.transadmin.szyunjizn.top/ws"),
    // 使用云集生产环境
    prod("https://aispeak.szyunjizn.cn", "wss://aispeak.szyunjizn.cn/ws"),
    // 使用禾泽海生产环境
    prod_hzh("https://trans.hezehai.com", "wss://trans.hezehai.com/ws");

    private final String gatewayUrl;
    private final String wsUrl;

    public String getUseEnv() {
        if (this == local_dev) return dev.name();
        if (this == local_test) return test.name();
        return this.name();
    }
}
