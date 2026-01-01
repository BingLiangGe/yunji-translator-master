package com.yunjivip.cloud.ws.gateway.test.standalone.factories;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

/**
 * @Author face
 * @Description 领域驱动设计-工厂(Factories)
 * @Date 2021/10/21
 **/
@Slf4j
public class WebSocketListenerFactory extends WebSocketListener{

  private static WebSocketListener instance;

  private WebSocketListenerFactory(){}

  public static synchronized WebSocketListener getInstance() {
    if (instance == null) {
      instance = new WebSocketListener(){
        @Override
        public void onOpen(WebSocket webSocket, Response response) {
          log.info("已连接");
          super.onOpen(webSocket, response);
        }

        @Override
        public void onMessage(WebSocket webSocket, String text) {
          log.info("已收到文本数据,{}",text);
        }

        @Override
        public void onMessage(WebSocket webSocket, ByteString bytes) {
          log.info("已收到二进制数据");
          super.onMessage(webSocket, bytes);
        }

        @Override
        public void onClosing(WebSocket webSocket, int code, String reason) {
          log.info("接收消息");
          super.onClosing(webSocket, code, reason);
        }

        @Override
        public void onClosed(WebSocket webSocket, int code, String reason) {
          log.info("收到一条Close消息，指示WebSocket的输入已关闭");
          super.onClosed(webSocket, code, reason);
        }

        @SneakyThrows
        @Override
        public void onFailure(WebSocket webSocket, Throwable t, Response response) {
          ResponseBody responseBody = response.body();
          log.error("发生了错误:{}",responseBody.byteString());
          super.onFailure(webSocket, t, response);
        }
      };
    }
    return instance;
  }
}
