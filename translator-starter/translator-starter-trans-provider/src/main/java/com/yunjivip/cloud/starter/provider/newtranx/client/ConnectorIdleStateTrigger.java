package com.yunjivip.cloud.starter.provider.newtranx.client;


import com.yunjivip.cloud.starter.provider.newtranx.base.Constant;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

@Slf4j
@Setter
@Sharable
public class ConnectorIdleStateTrigger extends ChannelInboundHandlerAdapter {

    private final WebSocketClient client;

    private String code;

    private String name;

    private String language;

//    private static final ByteBuf HEARTBEAT_SEQUENCE = Unpooled.unreleasableBuffer(Unpooled.copiedBuffer("Heartbeat",
//            CharsetUtil.UTF_8));

    public void setMeetingInfo(String code, String name, String language) {
        this.code = code;
        this.name = name;
        this.language = language;
    }

    public ConnectorIdleStateTrigger(WebSocketClient client) {
        this.client = client;
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        MDC.put("code", code);
        MDC.put("userName", "#IdleStateTrigger");
        MDC.put("timestamp", String.valueOf(System.currentTimeMillis()));

        try {
            if (evt instanceof IdleStateEvent) {
                IdleState state = ((IdleStateEvent) evt).state();
                if (state == IdleState.WRITER_IDLE) {
                    log.warn(Constant.WEBSOCKET_IDLE_STATE_LOG_TEMPLATE, "WRITER", this.client.getConnectionId(), System.currentTimeMillis());
                    //                // write heartbeat to server
                    //                Console.danger("发送心跳");
                    //                Channel channel = ctx.channel();
                    //                channel.writeAndFlush(new PingWebSocketFrame(HEARTBEAT_SEQUENCE));
                    //                Console.danger("Client 超时");
                } else if (state == IdleState.READER_IDLE) {
                    log.warn(Constant.WEBSOCKET_IDLE_STATE_LOG_TEMPLATE, "READER", this.client.getConnectionId(), System.currentTimeMillis());
                }
            } else {
                super.userEventTriggered(ctx, evt);
            }
        } finally {
            MDC.clear();
        }
    }
}
