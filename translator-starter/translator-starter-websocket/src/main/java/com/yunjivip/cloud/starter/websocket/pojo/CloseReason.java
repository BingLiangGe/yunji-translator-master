package com.yunjivip.cloud.starter.websocket.pojo;

/**
 * Session 关闭原因
 * <p>
 * Created by mike on 2025/06/17
 */
public enum CloseReason {

    SERVER_CLOSED, // 服务端关闭
    CLIENT_CLOSED, // 客户端关闭
    CLIENT_IDLE, // 客户端离线（心跳超时）
    ERROR, // 其他异常情况
}
