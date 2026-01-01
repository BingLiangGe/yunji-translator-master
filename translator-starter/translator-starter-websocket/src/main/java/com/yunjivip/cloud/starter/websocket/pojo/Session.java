package com.yunjivip.cloud.starter.websocket.pojo;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.model.AuthCache;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufAllocator;
import io.netty.channel.*;
import io.netty.channel.socket.DatagramChannel;
import io.netty.channel.socket.DatagramPacket;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;

import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.ByteBuffer;

/**
 * @author Yeauty
 * @version 1.0
 */
@Slf4j
public class Session {

    public static final String CONNECTED_TIME = "connectedTime"; // 建立连接时间
    public static final String CLOSE_TIME = "closeTime"; // 关闭连接时间
    public static final String CLOSE_REASON = "closeReason"; // session关闭原因
    public static final String AUTH_CACHE = "authCache"; // 设备认证信息缓存
    public static final String DEVICE_CONFIG = "deviceConfig"; // 设备配置
    public static final String BUSINESS_TYPE = "businessType"; // 请求业务类型
    public static final String BUSINESS_TYPE_USAGES = "businessTypeUsages"; // 可用业务类型权限
    public static final String DEVICE_BIND_INFOS = "deviceBindInfos"; // 设备共享绑定信息

    private final Channel channel;

    Session(Channel channel) {
        this.channel = channel;
    }

    public AuthCache getAuthCache() {
        return getAttribute(AUTH_CACHE);
    }

    public JSONObject getDeviceConfig() {
        return getAttribute(DEVICE_CONFIG);
    }

    public String getIp() {
        return getAttribute("ip");
    }

    public String getTag() {
        return getAttribute("tag");
    }

    public String getAppId() {
        return getAttribute("appId");
    }

    public String getFunc() {
        return getAttribute("func");
    }

    public String getUserId() {
        return getAttribute("userId");
    }

    public String getBusinessType() {
        return getAttribute(BUSINESS_TYPE);
    }

    /**
     * set subprotocols on {@link com.yunjivip.cloud.starter.websocket.annotation.BeforeHandshake}
     *
     * @param subprotocols
     */
    public void setSubprotocols(String subprotocols) {
        setAttribute("subprotocols", subprotocols);
    }

    public ChannelFuture sendText(String message) {
        if (!message.contains("CTRL")) {
            log.debug("Session回传客户端数据 -> userId:{}, tag:{}, content:{}", getUserId(), getTag(), message);
        }
        try {
            return channel.writeAndFlush(new TextWebSocketFrame(message));
        } catch (Exception e) {
            log.error(String.format("推送管道出现异常，userId:%s，tag:%s", getUserId(), getTag()), e);
        }
        return null;
    }

    public ChannelFuture sendText(ByteBuf byteBuf) {
        return channel.writeAndFlush(new TextWebSocketFrame(byteBuf));
    }

    public ChannelFuture sendText(ByteBuffer byteBuffer) {
        ByteBuf buffer = channel.alloc().buffer(byteBuffer.remaining());
        buffer.writeBytes(byteBuffer);
        return channel.writeAndFlush(new TextWebSocketFrame(buffer));
    }

    public ChannelFuture sendText(TextWebSocketFrame textWebSocketFrame) {
        return channel.writeAndFlush(textWebSocketFrame);
    }

    public ChannelFuture sendBinary(byte[] bytes) {
        ByteBuf buffer = channel.alloc().buffer(bytes.length);
        return channel.writeAndFlush(new BinaryWebSocketFrame(buffer.writeBytes(bytes)));
    }

    public ChannelFuture sendBinary(ByteBuf byteBuf) {
        return channel.writeAndFlush(new BinaryWebSocketFrame(byteBuf));
    }

    public ChannelFuture sendBinary(ByteBuffer byteBuffer) {
        ByteBuf buffer = channel.alloc().buffer(byteBuffer.remaining());
        buffer.writeBytes(byteBuffer);
        return channel.writeAndFlush(new BinaryWebSocketFrame(buffer));
    }

    public ChannelFuture sendBinary(BinaryWebSocketFrame binaryWebSocketFrame) {
        return channel.writeAndFlush(binaryWebSocketFrame);
    }

    public ChannelFuture send(WebSocketFrame webSocketFrame) {
        return channel.writeAndFlush(webSocketFrame);
    }

    public <T> void setAttributeIfAbsent(String name, T value) {
        if (getAttribute(name) == null) {
            setAttribute(name, value);
        }
    }

    public <T> void setAttribute(String name, T value) {
        AttributeKey<T> sessionIdKey = AttributeKey.valueOf(name);
        channel.attr(sessionIdKey).set(value);
    }

    public <T> T getAttribute(String name) {
        AttributeKey<T> sessionIdKey = AttributeKey.valueOf(name);
        return channel.attr(sessionIdKey).get();
    }

    public <T> T removeAttribute(String name) {
        AttributeKey<T> sessionIdKey = AttributeKey.valueOf(name);
        return channel.attr(sessionIdKey).getAndSet(null);
    }

    public Channel channel() {
        return channel;
    }

    /**
     * Returns the globally unique identifier of this {@link Channel}.
     */
    public ChannelId id() {
        return channel.id();
    }

    /**
     * Returns the configuration of this channel.
     */
    public ChannelConfig config() {
        return channel.config();
    }

    /**
     * Returns {@code true} if the {@link Channel} is open and may get active later
     */
    public boolean isOpen() {
        return channel.isOpen();
    }

    /**
     * Returns {@code true} if the {@link Channel} is registered with an {@link EventLoop}.
     */
    public boolean isRegistered() {
        return channel.isRegistered();
    }

    /**
     * Return {@code true} if the {@link Channel} is active and so connected.
     */
    public boolean isActive() {
        return channel.isActive();
    }

    /**
     * Return the {@link ChannelMetadata} of the {@link Channel} which describe the nature of the {@link Channel}.
     */
    public ChannelMetadata metadata() {
        return channel.metadata();
    }

    /**
     * Returns the local address where this channel is bound to.  The returned
     * {@link SocketAddress} is supposed to be down-cast into more concrete
     * type such as {@link InetSocketAddress} to retrieve the detailed
     * information.
     *
     * @return the local address of this channel.
     * {@code null} if this channel is not bound.
     */
    public SocketAddress localAddress() {
        return channel.localAddress();
    }

    /**
     * Returns the remote address where this channel is connected to.  The
     * returned {@link SocketAddress} is supposed to be down-cast into more
     * concrete type such as {@link InetSocketAddress} to retrieve the detailed
     * information.
     *
     * @return the remote address of this channel.
     * {@code null} if this channel is not connected.
     * If this channel is not connected but it can receive messages
     * from arbitrary remote addresses (e.g. {@link DatagramChannel},
     * use {@link DatagramPacket#recipient()} to determine
     * the origination of the received message as this method will
     * return {@code null}.
     */
    public SocketAddress remoteAddress() {
        return channel.remoteAddress();
    }

    /**
     * Returns the {@link ChannelFuture} which will be notified when this
     * channel is closed.  This method always returns the same future instance.
     */
    public ChannelFuture closeFuture() {
        return channel.closeFuture();
    }

    /**
     * Returns {@code true} if and only if the I/O thread will perform the
     * requested write operation immediately.  Any write requests made when
     * this method returns {@code false} are queued until the I/O thread is
     * ready to process the queued write requests.
     */
    public boolean isWritable() {
        return channel.isWritable();
    }

    /**
     * Get how many bytes can be written until {@link #isWritable()} returns {@code false}.
     * This quantity will always be non-negative. If {@link #isWritable()} is {@code false} then 0.
     */
    public long bytesBeforeUnwritable() {
        return channel.bytesBeforeUnwritable();
    }

    /**
     * Get how many bytes must be drained from underlying buffers until {@link #isWritable()} returns {@code true}.
     * This quantity will always be non-negative. If {@link #isWritable()} is {@code true} then 0.
     */
    public long bytesBeforeWritable() {
        return channel.bytesBeforeWritable();
    }

    /**
     * Returns an <em>internal-use-only</em> object that provides unsafe operations.
     */
    public Channel.Unsafe unsafe() {
        return channel.unsafe();
    }

    /**
     * Return the assigned {@link ChannelPipeline}.
     */
    public ChannelPipeline pipeline() {
        return channel.pipeline();
    }

    /**
     * Return the assigned {@link ByteBufAllocator} which will be used to allocate {@link ByteBuf}s.
     */
    public ByteBufAllocator alloc() {
        return channel.alloc();
    }

    public Channel read() {
        return channel.read();
    }

    public Channel flush() {
        return channel.flush();
    }

    public ChannelFuture close() {
        return close(CloseReason.SERVER_CLOSED);
    }

    public ChannelFuture close(CloseReason  closeReason) {
        setAttributeIfAbsent(Session.CLOSE_REASON, closeReason);
        setAttribute(Session.CLOSE_TIME, System.currentTimeMillis());
        return channel.close();
    }

    public ChannelFuture close(ChannelPromise promise) {
        setAttributeIfAbsent(Session.CLOSE_REASON, CloseReason.SERVER_CLOSED);
        setAttribute(Session.CLOSE_TIME, System.currentTimeMillis());
        return channel.close(promise);
    }

}
