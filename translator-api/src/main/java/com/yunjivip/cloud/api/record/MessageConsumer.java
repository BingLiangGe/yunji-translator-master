package com.yunjivip.cloud.api.record;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.record.business.AsrBusinessConsumer;
import com.yunjivip.cloud.api.record.business.TtBusinessConsumer;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息消费
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:51
 */
@Slf4j
@Component
public class MessageConsumer {

    @Autowired
    private AsrBusinessConsumer asrConsumer;

    @Autowired
    private TtBusinessConsumer ttConsumer;

    public void consumer(MessageInfo messageInfo) {
        try {
            WsApiCodeEnum action = WsApiCodeEnum.getAction(messageInfo.getAction());
            switch (action) {
                case ASR: {
                    asrConsumer.consumer(messageInfo);
                    break;
                }
                case TT: {
                    ttConsumer.consumer(messageInfo);
                    break;
                }
                default: {
                    break;
                }
            }
        } catch (Exception e) {
            log.error("消费者系统异常：", e);
        }
    }
}
