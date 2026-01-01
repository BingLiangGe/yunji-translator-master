/*
 * Copyright 2014 The Netty Project
 *
 * The Netty Project licenses this file to you under the Apache License,
 * version 2.0 (the "License"); you may not use this file except in compliance
 * with the License. You may obtain a copy of the License at:
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package com.yunjivip.cloud.starter.provider.newtranx.client;

import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.websocketx.BinaryWebSocketFrame;
import io.netty.handler.codec.http.websocketx.PingWebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketClientHandshakerFactory;
import io.netty.handler.codec.http.websocketx.WebSocketFrame;
import io.netty.handler.codec.http.websocketx.WebSocketVersion;
import io.netty.handler.codec.http.websocketx.extensions.compression.WebSocketClientCompressionHandler;
import io.netty.handler.ssl.SslContext;
import io.netty.handler.ssl.SslContextBuilder;
import io.netty.handler.ssl.util.InsecureTrustManagerFactory;
import io.netty.handler.timeout.IdleStateHandler;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
public class WebSocketClient {

  private final ConnectionWatchdog watchdog = new ConnectionWatchdog(this);
  private final ConnectorIdleStateTrigger idleStateTrigger = new ConnectorIdleStateTrigger(this);
  // 重连时缓存队列
  private final List<WebSocketFrame> frames = new ArrayList<>();
  protected Channel channel;
  protected String connectionId;
  private URI uri;
  private String host;
  private int port;
  private SslContext sslCtx;
  private ChannelFutureListener channelFutureListener;
  private Bootstrap bootstrap;
  private EventLoopGroup group;
  private WebSocketAdapter adapter;
  private final int maxContentLength = 1024*4;
  // 同步锁
  private Lock lock = new ReentrantLock();

  /**
   * @Author face
   * @Description 建立WS连接
   * @Date 2021/11/11
   **/
  public WebSocketClient(String url, WebSocketAdapter adapter) {
    try {
      this.uri = new URI(url);
      String scheme = uri.getScheme() == null ? "ws" : uri.getScheme();
      this.host = uri.getHost() == null ? "127.0.0.1" : uri.getHost();
      if (uri.getPort() == -1) {
        if ("ws".equalsIgnoreCase(scheme)) {
          this.port = 80;
        } else if ("wss".equalsIgnoreCase(scheme)) {
          this.port = 443;
        } else {
          this.port = -1;
        }
      } else {
        this.port = uri.getPort();
      }
      if (!"ws".equalsIgnoreCase(scheme) && !"wss".equalsIgnoreCase(scheme)) {
        System.err.println("Only WS(S) is supported.");
        return;
      }

      final boolean ssl = "wss".equalsIgnoreCase(scheme);
      if (ssl) {
        sslCtx = SslContextBuilder.forClient().trustManager(InsecureTrustManagerFactory.INSTANCE).build();
      } else {
        sslCtx = null;
      }

      this.adapter = adapter;
      this.channelFutureListener = future -> {
        channel = future.channel();
        if (future.isSuccess()) {
          log.info("新译WS重新连接服务器成功");
        } else {
          log.error("新译WS重新连接服务器失败,3秒后重新连接");
          future.channel().eventLoop().schedule(new Runnable() {
            @Override
            public void run() {
              reconnect();
            }
          }, 3, TimeUnit.SECONDS);
        }
      };
    } catch (Exception e) {
      log.error("新译建立WS连接异常",e);
    }
  }

  /**
   * @Author face
   * @Description 关闭连接
   * @Date 2021/11/11
   **/
  public void close() {
    try {
      this.watchdog.setReconnect(false);
      if (channel != null) {
        channel.close().sync();
        channel = null;
      }
      if (group != null) {
        group.shutdownGracefully();
        group = null;
      }
    } catch (InterruptedException e) {
      log.error("新译关闭WS连接异常",e);
      throw new RuntimeException(e.getMessage(), e);
    }
  }

  /**
   * @Author face
   * @Description 执行重连
   * @Date 2021/11/11
   **/
  public void reconnect() {
    try {
      this.adapter.reconnectBefore();
      this.bootstrap.handler(new ChannelInitializer<SocketChannel>() {
        @Override
        protected void initChannel(SocketChannel ch) {
          ChannelPipeline p = ch.pipeline();
          if (sslCtx != null) {
            p.addLast(sslCtx.newHandler(ch.alloc(), host, port));
          }
          //p.addLast(watchdog.handlers());
          p.addLast(handlers());
        }
      });
      this.doconnect();
    } catch (Exception e) {
      log.error("新译WS连接重试异常", e);
      throw new RuntimeException(e.getMessage(), e);
    }
  }

  /**
   * @Author face
   * @Description netty连接
   * @Date 2021/11/11
   **/
  public void connect() {
    try {
      group = new NioEventLoopGroup(5);
      this.bootstrap = new Bootstrap();
      this.bootstrap.group(group)
          .channel(NioSocketChannel.class)
          .handler(new ChannelInitializer<SocketChannel>() {
            @Override
            protected void initChannel(SocketChannel ch) {
              ChannelPipeline p = ch.pipeline();
              if (sslCtx != null) {
                p.addLast(sslCtx.newHandler(ch.alloc(), host, port));
              }
              //p.addLast(watchdog.handlers());
              p.addLast(handlers());
            }
          });
      this.doconnect();
    } catch (Exception e) {
      log.error("新译WS连接异常", e);
      throw new RuntimeException(e.getMessage(), e);
    }
  }

  /**
   * @Author face
   * @Description 建立连接
   * @Date 2021/11/11
   **/
  public void doconnect() {
    lock.lock();
    try {
      this.channel = this.bootstrap.connect(host, port).sync().channel();
      this.connectionId = this.channel.id().asLongText();
    } catch (Exception e) {
      log.error("新译WS建立连接失败重试", e);
      for (int i = 0; i < 10; i++) {
        try {
          this.channel = this.bootstrap.connect(host, port).sync().channel();
          break;
        } catch (Exception ex) {
          log.error("新译WS连接失败重试:{}", i, ex);
        }
      }

      if (this.channel == null || !this.channel.isOpen()) {
        throw new RuntimeException(e.getMessage(), e);
      }
      this.frames.stream().forEach(frame -> this.channel.writeAndFlush(frame));
      this.frames.clear();
    } finally {
      lock.unlock();
    }
  }

  /**
   * @Author face
   * @Description 连接handlers
   * @Date 2021/11/11
   **/
  public ChannelHandler[] handlers() {
    try {
      // Connect with V13 (RFC 6455 aka HyBi-17). You can change it to V08 or V00.
      // If you change it to V00, ping is not supported and remember to change
      // HttpResponseDecoder to WebSocketHttpResponseDecoder in the pipeline.
      final WebSocketClientHandler handler =
          new WebSocketClientHandler(this.adapter, WebSocketClientHandshakerFactory.newHandshaker(this.uri,
              WebSocketVersion.V13, null, false, this.adapter.getHeader()));

      return new ChannelHandler[]{
          watchdog,
          new IdleStateHandler(5, 5, 0, TimeUnit.SECONDS),
          idleStateTrigger,
          new HttpClientCodec(),
          new HttpObjectAggregator(maxContentLength),
          WebSocketClientCompressionHandler.INSTANCE,
          handler
      };
    } catch (Exception e) {
      log.error("新译WS ChannelHandler异常,{},{},{}",this.adapter.getName(),this.adapter.getCode(),this.adapter.getUrl(), e);
      throw new RuntimeException(e);
    }
  }

  /**
   * @Author face
   * @Description 传输数据
   * @Date 2021/11/11
   **/
  public void writeAndFlush(byte[] bytes) {
    ByteBuf binary = Unpooled.copiedBuffer(bytes);
    this.writeAndFlush(new BinaryWebSocketFrame(binary));
  }

  /**
   * @Author face
   * @Description 传输数据
   * @Date 2021/11/11
   **/
  public void writeAndFlush(WebSocketFrame frame) {
    lock.lock();
    try {
      if (this.channel != null && this.channel.isWritable()) {
        this.channel.writeAndFlush(frame);
      } else {
        this.frames.add(frame);
      }
    } finally {
      lock.unlock();
    }
  }

  /**
   * 是否可写
   *
   * @return
   */
  public boolean isWritable() {
    return this.channel != null && this.channel.isWritable();
  }

  public void ping() {
    this.channel.writeAndFlush(new PingWebSocketFrame());
  }

  public void closeWatchdog() {
    this.watchdog.setReconnect(false);
  }

  public boolean isWatchdog() {
    return this.watchdog.isReconnect();
  }

  public void resetAttempts() {
    this.watchdog.resetAttempts();
  }
}
