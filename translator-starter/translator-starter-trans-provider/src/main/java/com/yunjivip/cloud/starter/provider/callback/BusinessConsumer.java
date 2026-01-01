package com.yunjivip.cloud.starter.provider.callback;

import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;

/**
 * 消费者接口
 * @author: X-TAN
 * @date: 2021-05-11 11:02
 */
public interface BusinessConsumer {

    /**
     * 公用消费信息接口
     */
    void consumer(MessageInfo messageInfo);

}
