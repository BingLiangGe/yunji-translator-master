package com.yunjivip.cloud.starter.provider.newtranx.asr;

import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.io.FileUtils;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.LockSupport;

/**
 * @author John
 * @description TODO
 * @since 2022-06-07  11:45
 */
@Slf4j
@Component
public class Client {

    public static WebSocketClient client;
    private static final String url = "ws://221.122.93.198:8120/v2/recognize?from=";
    private static final String apiKey = "jS6BKdxI";

    private ClientMsgHandler clientMsgHandler;

    public static void main(String[] args) throws Exception {
        byte[] bytes = FileUtils.readFileToByteArray(new File("D:\\test\\1小时.pcm"));
        new Client().clients("zh-CN", bytes);
//        Map<String, String> httpHeaders = new HashMap<>();
//        httpHeaders.put("Content-Type", "audio/wav; samplerate=16000");
//        httpHeaders.put("apiKey", apiKey);
//        WebSocket webSocket = OkUtil.instance(url + "zh-CN")
//                .headers(httpHeaders)
//                .initPingWs(new WebSocketListener() {
//                    @Override
//                    public void onClosed(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
//                        log.warn("连接已关闭, code：{}, reason：{}", code, reason);
//                    }
//
//                    @Override
//                    public void onClosing(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
//                        log.warn("连接关闭中, code：{}, reason：{}", code, reason);
//                    }
//
//                    @Override
//                    public void onFailure(@NotNull WebSocket webSocket, @NotNull Throwable t, @Nullable Response response) {
//                        log.error("连接异常错误信息：{}", t.getMessage());
//                    }
//
//                    @Override
//                    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
//                        log.info("收到消息：{}", text);
//                    }
//
//                    @Override
//                    public void onMessage(@NotNull WebSocket webSocket, @NotNull ByteString bytes) {
//                        log.info("收到的消息：{}", bytes.utf8());
//                    }
//
//                    @Override
//                    public void onOpen(@NotNull WebSocket webSocket, @NotNull Response response) {
//                        log.info("连接成功：{}", response.code());
////                        super.onOpen(webSocket, response);
//                    }
//                });
//        int filePos = 0;
//        while (filePos < bytes.length) {
//            int copyLength = 720;
//            byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
//            filePos += copyLength;
//            webSocket.send(ByteString.of(audio));
//            Thread.sleep(20);
//        }
//        Thread.sleep(1000000);
    }

    public void clients(String form, byte[] bytes) {
        try {
            Map<String, String> httpHeaders = new HashMap<>();
            httpHeaders.put("Content-Type", "audio/wav; samplerate=16000");
            httpHeaders.put("apiKey", apiKey);
            client = new WebSocketClient(new URI(url + form), new Draft_6455(), httpHeaders, 10000) {
                @Override
                public void onOpen(ServerHandshake arg0) {
                    log.info("连接成功，{}", arg0);
                    log.info(String.valueOf(arg0.getHttpStatus()));
                }

                @Override
                public void onMessage(String arg0) {
                    System.out.println("收到消息" + arg0);
                }

                @Override
                public void onError(Exception arg0) {
                    arg0.printStackTrace();
                    System.out.println("发生错误已关闭");
                }

                @Override
                public void onClose(int arg0, String arg1, boolean arg2) {
                    log.info("{},{},{}", arg0, arg1, arg2);
                    System.out.println("链接已关闭");
                }

                @Override
                public void onMessage(ByteBuffer bytes) {
                    log.info("收到的消息，{}", new String(bytes.array(), StandardCharsets.UTF_8));
                    System.out.println(new String(bytes.array(), StandardCharsets.UTF_8));
//                    clientMsgHandler.message(bytes.array());
                }
            };
            client.connect();
            Thread.sleep(100L);
            if (bytes.length > 0) {
                send(bytes);
            }
        } catch (Exception e) {
            log.info("e,{}", e.getMessage(), e);
            e.printStackTrace();
        }
    }

    /**
     * 推送消息给新译
     *
     * @param bytes
     */
    public void send(byte[] bytes) {
        try {
            int filePos = 0;
            int num = 0;
            while (filePos < bytes.length) {
                num++;
                int copyLength = 720;
                byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
                filePos += copyLength;
                client.send(audio);
                Thread.sleep(20);
            }
            Thread.sleep(5000);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
