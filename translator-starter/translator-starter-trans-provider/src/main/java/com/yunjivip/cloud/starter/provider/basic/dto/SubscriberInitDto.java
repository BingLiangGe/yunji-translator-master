package com.yunjivip.cloud.starter.provider.basic.dto;

import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.function.Consumer;

/**
 * 订阅者初始化超类
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@Data
@Accessors(chain = true)
public class SubscriberInitDto {

    /**
     * 消息消费者
     */
    protected BusinessConsumer messageConsumer;

    /**
     * 使用完成回调
     */
    protected Consumer<String> endCallback;
}
