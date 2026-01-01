package com.yunjivip.cloud.ws.gateway.test.asr;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * ASR测试类
 *
 * @author: X-TAN
 * @date: 2021-05-11 13:45
 */
@Slf4j
public class IflytekAtTest {

    @SneakyThrows
    public static void main(String[] args) {
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                log.info(text);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                super.onMessage(webSocket, bytes);
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                super.onClosing(webSocket, code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                super.onClosed(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
        WebSocket webSocket = OkUtil.instance("ws://test.transadmin.szyunjizn.top/ws")
                .header("token", "eyJhbGciOiJIUzI1NiJ9.eyJ0YWciOiIwMjEyMzQwOTIxOTUiLCJmdW5jIjoiMSIsImV4cCI6MTcyNjgxNDIzNiwidXNlcklkIjoiMTgyMDQxMTUxMTk5OTM3MzMxNCIsImFwcElkIjoiMTAwMDQifQ.SK52cDTv1oblhCp14ctMtmuAEv9xYqoKB-eVOfvLxQk")
                .header("tokenVersion", "test")
                .method(HttpMethod.WS)
                .initWs(listener);
        AtsRequest dto = new AtsRequest();
        dto.setFlag("start");
        dto.setFrom(122);
        dto.setTo(26);
        dto.setAction("ats");
        dto.setSeq("12345226");
        dto.setAsrFormat("pcm");
        dto.setTtsFormat("mp3");
        dto.setDc(true);
        System.out.println("请求参数：" + JSON.toJSONString(dto));
        webSocket.send(JSONObject.toJSONString(dto));
        String file1 = "/Users/tanx/Desktop/2.pcm";
        try (FileInputStream fs = new FileInputStream(file1)) {
            byte[] buffer = new byte[1280];
            while (true) {
                int len = fs.read(buffer);
                if (len == -1) {
                    break;
                }
                byte[] bytes = Arrays.copyOf(buffer, len);
                webSocket.send(ByteString.of(ByteBuffer.wrap(bytes)));
                Thread.sleep(10);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        dto.setFlag("end");
        System.out.println("发送完毕:end");
        webSocket.send(JSONObject.toJSONString(dto));
        Thread.sleep(1000*60);
    }
}
