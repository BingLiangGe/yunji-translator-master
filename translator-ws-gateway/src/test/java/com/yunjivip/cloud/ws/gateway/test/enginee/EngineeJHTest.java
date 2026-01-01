package com.yunjivip.cloud.ws.gateway.test.enginee;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.jetbrains.annotations.NotNull;

import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Slf4j
public class EngineeJHTest {
    static volatile boolean openFlag = false;

    private static WebSocket open() {
        WebSocket webSocket = OkUtil.instance("ws://test-sz.yunjivip.cn/ws")
//        WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn/trans/ws")
                .header("token","eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MjE4NDAyODYsImNsYWltIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.UUyNDyylDSNWoRCkyR4piAv2Vjp3s0oLRH-9NZ-B2uI")
                .method(HttpMethod.WS)
                .initWs(new WebSocketListener() {
                    @Override
                    public void onOpen(@NotNull WebSocket webSocket, @NotNull Response response) {
                        super.onOpen(webSocket, response);
                        log.info("链接成功 - start");
                        openFlag = true;
                    }

                    @Override
                    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
                        log.info(text);
                        super.onMessage(webSocket, text);
                    }
                });
        while (!openFlag) {
        }
        return webSocket;
    }

    @SneakyThrows
    public static void main(String[] args) {
        ConcurrentHashMap<WebSocket, String> webSockets = new ConcurrentHashMap<>();
        for (int i = 0; i < 1; i++) webSockets.put(open(), "");
        Thread.sleep(2000);
        start(webSockets);
        EngineeCore engineeCore = new EngineeCore("/Users/x-tan/Desktop/test.wav");
        engineeCore.startRecognize();
        Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(() -> {
            byte[] poll = engineeCore.queue.poll();// 320 byte pcm
            if (null == poll) return;
            //检测静音 发送end与切换新seq继续start
            if (isSilence()) {
                end(webSockets);
                start(webSockets);
            }
            //转换为opus音频上送
            webSockets.forEach((ws, seq) -> new Thread(() -> ws.send(ByteString.of(ByteBuffer.wrap(poll)))).start());
        }, 0, 10, TimeUnit.MILLISECONDS); // 定时10毫秒发送320帧录音音频数据
        System.out.println("输入任意字符退出");
        Scanner scanner = new Scanner(System.in);
        if (scanner.next().length() > 0) {
            engineeCore.stop();
        }
        end(webSockets);
        while (true) {
        }
    }

    static Long startTime;
    static Long currentTime;
    static int frameTime = 10;

    /**
     * 假装静音检测
     */
    private static boolean isSilence() {
        if (null == startTime) {
            currentTime = System.currentTimeMillis();
            startTime = currentTime;
        } else currentTime = currentTime + frameTime;
        // 去检验静音
        if (currentTime - startTime >= 10000) {
            currentTime = null;
            startTime = null;
            return true;
        }
        return false;
    }

    private static void start(ConcurrentHashMap<WebSocket, String> webSockets) {
        //添加seq标识
        List<String> seqs = seqs(webSockets.size());
        int index = 0;
        for (WebSocket webSocket : webSockets.keySet()) {
            webSockets.put(webSocket, seqs.get(index));
            index++;
        }
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("action", "ASR");
        jsonObject.put("flag", "start");
        jsonObject.put("asrFormat", "pcm");
        jsonObject.put("from", "122");
        jsonObject.put("dc", true);
        webSockets.forEach((key, value) -> {
            jsonObject.put("seq", value);
            log.info("start:"+value);
            key.send(jsonObject.toJSONString());
        });
    }

    private static List<String> seqs(int count) {
        HashSet<String> seqs = new HashSet<>();
        while (seqs.size() != count) seqs.add(SnowFlake.nextStrId() + new Random().nextInt(100000));
        return new ArrayList<>(seqs);
    }


    private static void end(ConcurrentHashMap<WebSocket, String> webSockets) {
        JSONObject end = new JSONObject();
        end.put("action", "ASR");
        end.put("flag", "end");
        webSockets.forEach((key, value) -> {
            end.put("seq", value);
            log.info("end:"+value);
            key.send(end.toJSONString());
        });
    }
}

