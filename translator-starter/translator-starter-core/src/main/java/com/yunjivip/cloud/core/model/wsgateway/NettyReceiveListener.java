package com.yunjivip.cloud.core.model.wsgateway;


import io.netty.channel.Channel;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author face
 * @Description netty消息回调监听
 * @Date 2021/11/11
 **/
@Slf4j
@Setter
@Getter
public abstract class NettyReceiveListener {

  public abstract void receive(Channel channel, TextWebSocketFrame frame);

}
