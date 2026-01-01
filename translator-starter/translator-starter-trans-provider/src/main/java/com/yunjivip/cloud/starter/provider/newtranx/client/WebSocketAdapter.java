package com.yunjivip.cloud.starter.provider.newtranx.client;


import io.netty.channel.Channel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.websocketx.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.Charsets;

/**
 * WebSocketAdapter
 *
 */
@Slf4j
@Setter
@Getter
public abstract class WebSocketAdapter {

//    private String markname;


    // 创建时间
    protected Date beginDate;

    public DefaultHttpHeaders getHeader() {
        return new DefaultHttpHeaders();
    }

    public void reconnectBefore() {

    }

    public WebSocketAdapter() {
    }

//    public WebSocketAdapter(String markname) {
//        this.markname = markname;
//    }

    /**
     * 连接成功
     */
    public abstract void disconnect(Channel channel);

    public abstract void connected(Channel channel);

    public void receive(Channel channel, WebSocketFrame frame) {
        if (frame instanceof TextWebSocketFrame) {
            this.receive(channel, (TextWebSocketFrame) frame);
        } else if (frame instanceof BinaryWebSocketFrame) {
            this.receive(channel, (BinaryWebSocketFrame) frame);
        } else if (frame instanceof PingWebSocketFrame) {
            this.receive(channel, (PingWebSocketFrame) frame);
        } else if (frame instanceof PongWebSocketFrame) {
            this.receive(channel, (PongWebSocketFrame) frame);
        } else if (frame instanceof CloseWebSocketFrame) {
            this.receive(channel, (CloseWebSocketFrame) frame);
        }
    }

    public abstract void receive(Channel channel, TextWebSocketFrame frame);


    public void receive(Channel channel, BinaryWebSocketFrame frame) {
        // 忽略
    }

    public void receive(Channel channel, PingWebSocketFrame frame) {
        channel.writeAndFlush(new PongWebSocketFrame());
    }

    public void receive(Channel channel, PongWebSocketFrame frame) {
        // 忽略 Pong 帧
    }

    public void receive(Channel channel, CloseWebSocketFrame frame) {
        log.info("RECEIVE: {}", frame.content().toString(Charsets.UTF_8));
    }

    public abstract String getCode();

    public abstract String getName();

    public abstract String getUrl();

}
