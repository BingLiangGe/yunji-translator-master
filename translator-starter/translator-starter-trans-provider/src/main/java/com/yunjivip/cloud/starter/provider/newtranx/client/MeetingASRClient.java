package com.yunjivip.cloud.starter.provider.newtranx.client;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.model.wsgateway.NettyReceiveListener;
import com.yunjivip.cloud.starter.provider.newtranx.base.Console;
import com.yunjivip.cloud.starter.provider.newtranx.base.Constant;
import io.netty.channel.Channel;
import io.netty.handler.codec.http.DefaultHttpHeaders;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import java.text.MessageFormat;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

/**
 * WebSocketClient
 */
@Slf4j
@Setter
@Getter
public class MeetingASRClient extends WebSocketAdapter {

    private String code = "meeting";

    private String name = "新译Client";

    // 语音识别的语种
    private String url;

    private String apiKey;

    private String language;

    private String sid;

    private WebSocketClient client;

    private NettyReceiveListener nettyReceiveListener;

    public MeetingASRClient(@NotNull String apiKey,@NotNull String language,@NotNull String url) {
        this.apiKey = apiKey;
        this.language = language;
        this.url = url;
    }

    /**
     * @Author face
     * @Description 通讯写数据
     * @Date 2021/11/11
     **/
    public void writeAndFlush(byte[] bytes) {
        this.client.writeAndFlush(bytes);
    }

    /*
     * @Author face
     * @Description 关闭客户端
     * @Date 2021/11/11
     **/
    public void close() {
        if (this.client != null) {
            log.info("新译客户端连接池关闭");
            this.client.close();
        }
    }

    /**
     * @Author face
     * @Description 建立连接
     * @Date 2021/11/11
     **/
    public void connect() {
        this.client = new WebSocketClient(MessageFormat.format(this.url, this.language), this);
        this.client.connect();
    }

    /**
     * @Author face
     * @Description 释放连接
     * @Date 2021/11/11
     **/
    @Override
    public void disconnect(Channel channel) {
        log.info("新译ASRClient释放连接");
    }

    /**
     * @Author face
     * @Description 重连
     * @Date 2021/11/11
     **/
    @Override
    public void reconnectBefore() {
        Console.PRINTLN("重新连接", "OnlineWebSocketSpeechAdapter.reconnectBefore()");
    }

    @Override
    public DefaultHttpHeaders getHeader() {
        try {
            DefaultHttpHeaders headers = new DefaultHttpHeaders();
            headers.set("Content-type", "audio/wav; samplerate=16000");
            headers.set("ApiKey", this.apiKey);
            return headers;
        } catch (Exception e) {
            throw new RuntimeException("新译ASRClient获取Header失败", e);
        }
    }

    @Override
    public void receive(Channel channel, TextWebSocketFrame frame) {
        JSONObject fragment = JSON.parseObject(frame.text());
        int type = fragment.getIntValue("type");
        String text = fragment.getString("text");
        String language = fragment.getString("language");
        if(nettyReceiveListener !=null){
            nettyReceiveListener.receive(channel,frame);
        }
        if (type == 0) {
            if (fragment.getBooleanValue("paragraph")) {
                Console.PRIMARY.reprintln("原文[" + language + "] " + fragment.getString("id"), text);
            } else {
                Console.DANGER.reprint("原文[" + language + "] " + fragment.getString("id"), text);
            }
        } else if (type == 1) {
            // 译文
            Console.INFO.reprintln("译文[" + language + "] " + fragment.getString("id"), text);
        } else if (type == 2) {
            // 译音
            Console.INFO.reprintln("译音[" + language + "] " + fragment.getString("id"), text);
        } else if (type == 3) {
            // 原音
            Console.INFO.reprintln("原音[" + language + "] " + fragment.getString("id"), text);
        } else {
            if (type == Constant.EventType.connected.getCode()) {
                this.client.resetAttempts();
            }
            Console.WARNING.reprintln(String.valueOf(type), fragment.getString("text"));
        }
    }

    /**
     * 连接成功
     * @param channel
     */
    @Override
    public void connected(Channel channel) {
        log.info("新译ASRClient连接成功");
    }
}
