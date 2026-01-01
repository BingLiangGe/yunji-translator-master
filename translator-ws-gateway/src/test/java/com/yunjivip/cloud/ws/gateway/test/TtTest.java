package com.yunjivip.cloud.ws.gateway.test;

import com.yunjivip.cloud.ws.gateway.model.request.TtRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TtTest {

    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(TtRequest.class)
                .steps(() -> dto -> {
                    dto.setFrom(122);
                    dto.setTo(26);
                    dto.setText("你好你好");
                }).execute();
    }
}
