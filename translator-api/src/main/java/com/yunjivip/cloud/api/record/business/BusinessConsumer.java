package com.yunjivip.cloud.api.record.business;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;

/**
 * 消费者接口
 *
 * @author: X-TAN
 * @date: 2021-05-11 11:02
 */
public interface BusinessConsumer {

    /**
     * 公用消费信息接口
     *
     * @param messageInfo
     */
    void consumer(MessageInfo messageInfo);

}
