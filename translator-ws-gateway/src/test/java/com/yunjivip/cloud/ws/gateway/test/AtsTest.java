package com.yunjivip.cloud.ws.gateway.test;

import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.extern.slf4j.Slf4j;

/**
 * ATS测试类
 *
 * @author: X-TAN
 * @date: 2021-05-11 13:45
 */
@Slf4j
public class AtsTest {

    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(AtsRequest.class)
                .microphoneInput()
                .steps(() -> dto -> {
                    dto.setFrom(122);
                    dto.setTo(26);
                    dto.setAsrFormat("pcm");
                    dto.setTtsFormat("mp3");
                    dto.setAuto(1);
                }).execute();
    }
}
