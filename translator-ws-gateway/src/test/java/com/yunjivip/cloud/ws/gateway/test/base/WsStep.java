package com.yunjivip.cloud.ws.gateway.test.base;

import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;

import java.util.function.Consumer;

/**
 * Ws请求步骤
 * <p>
 * Created by mike on 2025/06/20
 */
public interface WsStep<R extends BaseRequest> {

    /**
     * 开始
     */
    Consumer<R> start();

    /**
     * doing
     */
    default Consumer<R> doing() {
        return null;
    }

    /**
     * 结束
     */
    default Consumer<R> end() {
        return null;
    }
}
