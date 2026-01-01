package com.yunjivip.cloud.starter.provider.newtranx.client;

/**
 * ConnectionWatchdog
 * <p>
 * 链路检测狗
 *
 */

import com.yunjivip.cloud.starter.provider.newtranx.base.Constant;
import com.yunjivip.cloud.starter.provider.newtranx.base.ErrorType;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

@Slf4j
@Setter
@Sharable
public class ConnectionWatchdog extends ChannelInboundHandlerAdapter {

    private final WebSocketClient client;

    private boolean reconnect = true;

    private int attempts = 0;

    private int attemptsMaxSize = 5;

    private String code;

    private String name;

    private String language;

    public ConnectionWatchdog(WebSocketClient client) {
        this.client = client;
    }

    public void setMeetingInfo(String code, String name, String language) {
        this.code = code;
        this.name = name;
        this.language = language;
    }

    /**
     * channel链路每次active的时候，将其连接的次数重新0
     */
    @Override
    public void channelActive(ChannelHandlerContext ctx) {
//        this.attempts = 0;
        ctx.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        ctx.fireChannelInactive();
        try {
            if (reconnect && this.attempts < this.attemptsMaxSize) {
                MDC.put("code", code);
                MDC.put("userName", "#Watchdog");
                MDC.put("timestamp", String.valueOf(System.currentTimeMillis()));
                try {
                    // 断线重连
                    log.error(Constant.WEBSOCKET_RECONNECT_LOG_TEMPLATE, this.client.getConnectionId(), this.language, System.currentTimeMillis(), attemptsMaxSize, this.attempts + 1);
                } finally {
                    MDC.clear();
                }
                client.reconnect();
                attempts++;
            } else if (this.attempts < this.attemptsMaxSize) {
                throw ErrorType.TypeCode.format(Constant.ResultCode.ASR_UNAVAILABLE, "语音识别引擎连接失败");
            }
        } finally {
            ctx.close();
//            this.client.close();
        }
    }

    public void resetAttempts() {
        this.attempts = 0;
    }

    public void setReconnect(boolean reconnect) {
        this.reconnect = reconnect;
    }

    public boolean isReconnect() {
        return reconnect;
    }
}

