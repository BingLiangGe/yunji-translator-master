package com.yunjivip.cloud.starter.websocket.pool;


import com.yunjivip.cloud.starter.websocket.pojo.Session;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class ThreadPoolProcessor {


    @Async("pingExecutor")
    public void ping(Session session) throws IOException {

    }
}
