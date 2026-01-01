package com.yunjivip.cloud.ws.gateway.test;

import com.yunjivip.cloud.ws.gateway.model.request.TtsRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.extern.slf4j.Slf4j;

/**
 * Tts测试类
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:51
 */
@Slf4j
public class TtsTest {

    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(TtsRequest.class)
                .steps(() -> dto -> {
                    dto.setTo(26);
                    dto.setText("hello");
                    dto.setTtsFormat("mp3");
                }).execute();
    }
}
