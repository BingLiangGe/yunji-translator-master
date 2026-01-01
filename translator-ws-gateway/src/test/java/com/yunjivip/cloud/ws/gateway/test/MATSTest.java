package com.yunjivip.cloud.ws.gateway.test;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.model.request.MatsRequest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;

/**
 * ATS测试类
 *
 * @author: X-TAN
 * @date: 2021-05-11 13:45
 */
@Slf4j
public class MATSTest {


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
//        WebSocket webSocket = OkUtil.instance("ws://test.translation.yunjivip.cn/ws")
//        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn/trans/ws")
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999")
//        WebSocket webSocket = OkUtil.instance("ws://test-hw.smart.ws.szyunjizn.top/ws")
                //WebSocket webSocket = OkUtil.instance("ws://test-hw.smart.ws.szyunjizn.top:7999")
                .header("token", "eyJhbGciOiJIUzI1NiJ9.eyJhcHBCaXpJZCI6InVGSm11YXBTcGViczFiZnJldVN5OVVoZXBHelVMcmZzIiwidGFnIjoiMmFiY2U1YWVkMzJkIiwiZXhwIjoxNjUwOTU5MjgyfQ.OO90qSDAm8Fe-SYIhE-1utzE_VElo7GEdcHqtqYjmkw")
                .method(HttpMethod.WS).initWs(listener);

        String[] paths = new String[]{"D:/test/446426564612063232.ogg", "D:/test/446428386470920192.ogg", "D:/test/446467420450717696.ogg", "D:/test/446484041923821568.ogg"};

        String mergerId = "123123123123";
        for (int i = 0; i < paths.length; i++) {
            boolean lastFlag = false;
            if (i == paths.length - 1) {
                lastFlag = true;
            }
            long timestamp = System.currentTimeMillis();
            String seq = String.valueOf(timestamp);
            MatsRequest dto = new MatsRequest();
            dto.setFlag("start");
            dto.setFrom(122);
            dto.setTo(26);
            dto.setAction("mats");
            dto.setSeq(seq);
            dto.setMergerId(mergerId);
            dto.setTimestamp(timestamp);
            dto.setLastFlag(lastFlag);
            dto.setAsrFormat("opus_ogg");
            dto.setTtsFormat("mp3");
            dto.setDc(true);
            System.out.println(JSON.toJSONString(dto));
            webSocket.send(dto.toJSONString());
            try {
                Path path = Paths.get(paths[i]);
                byte[] audioBytes = Files.readAllBytes(path);
                int filePos = 0;
                while (filePos < audioBytes.length) {
                    int copyLength = Math.min(audioBytes.length - filePos, 100);
                    byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                    filePos += copyLength;
                    webSocket.send(ByteString.of(ByteBuffer.wrap(audio)));
                    Thread.sleep(10);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            dto.setFlag("end");
            log.info("测试end");
            webSocket.send(JSONObject.toJSONString(dto));
        }

        CountDownLatch countDown = new CountDownLatch(1);
        countDown.await();

    }

}
