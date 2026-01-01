package com.yunjivip.cloud.ws.gateway.test;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;

import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * ASR测试类
 *
 * @author: X-TAN
 * @date: 2021-05-11 13:45
 */
@Slf4j
public class ConrrentASRTest {

    private static final int TEST_COUNT = 5;

    private static final AtomicInteger CONNECTION_COUNT = new AtomicInteger(0);

    private static final HashSet<String> SEQ_SET = new HashSet<>(TEST_COUNT);

    private static WebSocketListener listener() {
        return new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("连接数量:{}", CONNECTION_COUNT.incrementAndGet());
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                AsrResponse response = JSON.parseObject(text, AsrResponse.class);
                synchronized (SEQ_SET) {
                    if (StringUtils.isNotBlank(response.getSeq())) {
                        SEQ_SET.add(response.getSeq());
                        log.info("第【{}】个结果，seq:{}, text:{}", SEQ_SET.size(), response.getSeq(), response.getText());
                        if(StringUtils.isBlank(response.getText())){
                            log.info(text);
                        }

                    } else {
                        log.info(text);
                    }
                }
            }
        };
    }

    /**
     * 创建TEST_COUNT个连接
     *
     * @return
     */
    private static List<WebSocket> webSockets() {
        List<WebSocket> webSockets = new ArrayList<>();
        Stream.iterate(0, i -> i++).limit(TEST_COUNT).parallel().forEach(item -> {
//            webSockets.add(OkUtil.instance("ws://test-sz.yunjivip.cn/ws")
            webSockets.add(OkUtil.instance("ws://localhost:7999")
                    .header("token", "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MzkzNzU3MDgsImFwcEJpeklkIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.Oian6PXZDc4EgaRmKSt54dORiIu5fn5WSSrvFqe_xW8")
                    .method(HttpMethod.WS).initWs(listener()));
        });
        return webSockets;
    }

    private static List<ByteString> doing() {
        List<ByteString> bytes = new ArrayList<>();
        try {
            Path path = Paths.get("D:/test/中文新闻联播.ogg");
            byte[] audioBytes = Files.readAllBytes(path);
            int filePos = 0;
            while (filePos < audioBytes.length) {
                int copyLength = Math.min(audioBytes.length - filePos, 100);
                byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                filePos += copyLength;
                bytes.add(ByteString.of(ByteBuffer.wrap(audio)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        log.info("请求的音频流初始化完毕");
        return bytes;
    }

    private static AsrRequest start(String seq) {
        AsrRequest start = new AsrRequest();
        start.setFlag("start");
        start.setFrom(122);
        start.setAction("asr");
        start.setAsrFormat("opus_ogg");
//        start.setDc(true);
        start.setSeq(seq);
        return start;
    }

    private static AsrRequest end(String seq) {
        AsrRequest end = new AsrRequest();
        end.setFlag("end");
        end.setAction("asr");
        end.setSeq(seq);
        return end;
    }

    /**
     * 生成seq -> websocket的键值对map
     *
     * @param webSockets
     * @return
     */
    private static Map<String, WebSocket> seqWebSocketMap(List<WebSocket> webSockets) {
        HashMap<String, WebSocket> map = new HashMap<>();
        HashSet<String> seqs = new HashSet<>(webSockets.size());
        while (seqs.size() != webSockets.size()) seqs.add(SnowFlake.nextStrId());
        List<String> collect = new ArrayList<>(seqs);
        for (int i = 0; i < collect.size(); i++) {
            map.put(collect.get(i), webSockets.get(i));
        }
        log.info("键值对生成完毕");
        return map;
    }

    @SneakyThrows
    public static void main(String[] args) {
        List<WebSocket> webSockets = webSockets();
        while (TEST_COUNT != CONNECTION_COUNT.get()) {
        }
        List<ByteString> doing = doing();
        Map<String, WebSocket> stringWebSocketMap = seqWebSocketMap(webSockets);
        log.info("start");
        asr(stringWebSocketMap, doing);
        while (true) {
        }
    }

    private static void asr(Map<String, WebSocket> seqWebSocketMap, List<ByteString> doing) {
        CountDownLatch countDownLatch = new CountDownLatch(1);
        for (Map.Entry<String, WebSocket> entry : seqWebSocketMap.entrySet()) {
            new Thread(() -> {
                try {
                    countDownLatch.await();
                    String seq = entry.getKey();
                    WebSocket webSocket = entry.getValue();
                    webSocket.send(JSON.toJSONString(start(seq))); //start
                    for (ByteString byteString : doing) {
                        webSocket.send(byteString);
                        Thread.sleep(10);
                    }
                    webSocket.send(JSON.toJSONString(end(seq))); //end
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
        countDownLatch.countDown();
    }
}
