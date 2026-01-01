package com.yunjivip.cloud.ws.gateway.test;

import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.extern.slf4j.Slf4j;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Slf4j
public class SATSTest {

    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(SatsRequest.class)
                .microphoneInput()
                .prettyPrint()
                .steps(() -> dto -> {
                    dto.setFrom(122);
                    dto.setTo(26);
                    dto.setAsrFormat("opus");
                    dto.setTtsFormat("mp3");
                    dto.setBusinessType("TALK_TRANS");
                    dto.setAuto(1);
                    dto.setSound(2);
                    dto.setTtEnable(1);
                    dto.setTtsEnable(0);
                }).execute();
    }
}
