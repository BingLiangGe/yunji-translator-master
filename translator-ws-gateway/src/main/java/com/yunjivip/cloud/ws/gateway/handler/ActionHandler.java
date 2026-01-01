package com.yunjivip.cloud.ws.gateway.handler;


import com.yunjivip.cloud.starter.websocket.pojo.Session;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

/**
 * Action服务接口
 *
 * @author: X-TAN
 * @date: 2021-05-10 19:48
 */
public interface ActionHandler {

    /**
     * 处理具体的action服务
     * @param session
     * @param message
     */
    void messageHandler(Session session, String message);

    /**
     * 处理具体的action服务
     * @param sid
     * @param bytes
     */
    default void binaryHandler(String sid, byte[] bytes) {
    }

    /**
     * 处理具体的action服务
     * @param sid
     * @param byteBuf
     */
    default void binaryHandler(String sid, ByteBuf byteBuf) {
        binaryHandler(sid, ByteBufUtil.getBytes(byteBuf));
    }
}
