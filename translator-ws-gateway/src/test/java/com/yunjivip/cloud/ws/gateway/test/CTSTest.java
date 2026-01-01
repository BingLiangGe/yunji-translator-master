package com.yunjivip.cloud.ws.gateway.test;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.extern.slf4j.Slf4j;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Slf4j
public class CTSTest {

    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(CtRequest.class)
                .microphoneInput()
                .steps(() -> dto -> {
                    dto.setAsrFormat("opus");
                    dto.setSeq(SnowFlake.nextStrId());
                    dto.setBusinessType("TALK_TRANS");
                    dto.setApiCode(CtRequest.ApiCode.create);
                    dto.setRequest(new JSONObject()
                            .fluentPut("langId", 122)
                            .fluentPut("nickname", "MIKE")
                            .fluentPut("conversationId", "")
                    );
                }).execute();
    }

}
