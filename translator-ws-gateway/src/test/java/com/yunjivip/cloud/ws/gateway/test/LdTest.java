package com.yunjivip.cloud.ws.gateway.test;

import com.google.common.collect.Lists;
import com.yunjivip.cloud.ws.gateway.model.request.LdRequest;
import com.yunjivip.cloud.ws.gateway.test.base.Env;
import com.yunjivip.cloud.ws.gateway.test.base.WsTest;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

/**
 * Tt测试类
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:51
 */
@Slf4j
public class LdTest {
    @SneakyThrows
    public static void main(String[] args) {
        WsTest.create()
                .env(Env.test)
                .tag("MIKE123456")
                .request(LdRequest.class)
                .steps(() -> dto -> {
                    dto.setTextlist(Lists.newArrayList("Habari"));
                }).execute();
    }
}
