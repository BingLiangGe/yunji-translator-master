package com.yunjivip.cloud.ws.gateway.test;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.model.request.TtRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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
public class ConrrentTtTest {

    private static final int TEST_COUNT = 200;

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
                    SEQ_SET.add(response.getSeq());
                    log.info("第【{}】个结果，seq:{}, text:{}", SEQ_SET.size(), response.getSeq(), response.getText());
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
            webSockets.add(OkUtil.instance("ws://test-sz.yunjivip.cn/ws/")
                    .header("token", "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MjE4NDAyODYsImNsYWltIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.UUyNDyylDSNWoRCkyR4piAv2Vjp3s0oLRH-9NZ-B2uI")
                    .method(HttpMethod.WS).initWs(listener()));
        });
        return webSockets;
    }


    private static TtRequest getRequest(String seq) {
        TtRequest dto = new TtRequest();
        dto.setFrom(122);
        dto.setTo(26);
        dto.setText("你好啊，我叫赛利亚！");
        dto.setAction("tt");
        dto.setSeq(seq);
        return dto;
    }


    @SneakyThrows
    public static void main(String[] args) {
        List<WebSocket> webSockets = webSockets();
        while (TEST_COUNT != CONNECTION_COUNT.get()) {
        }
        log.info("start");
        tt(webSockets);
        CountDownLatch countDownLatch = new CountDownLatch(1);
        countDownLatch.await();
    }

    private static void tt(List<WebSocket> webSockets) {
        CountDownLatch countDownLatch = new CountDownLatch(1);
        for (WebSocket webSocket : webSockets) {
            new Thread(() -> {
                try {
                    countDownLatch.await();
                    webSocket.send(JSON.toJSONString(getRequest(SnowFlake.nextStrId())));
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }).start();
        }
        countDownLatch.countDown();
    }
}
