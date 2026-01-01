package com.yunjivip.cloud.core.enums;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
public enum QueueEnum {
    //翻译队列
    PROVIDER("provider","amp.direct.trans.provider","amp.direct.trans.provider.routing"),
    //翻译结果回调队列
    CALLBACK("callback","amp.direct.trans.callback","amp.direct.trans.callback.routing"),
    //翻译死信队列
    PROVIDER_DLX("provider_dlx","amp.dlx.trans.provider.exchange","amp.dlx.trans.provider.routing"),
    //翻译回调死信队列
    CALLBACK_DLX("callback_dlx","amp.dlx.trans.callback.exchange","amp.dlx.trans.callback.routing");


    private String queueName;

    private String exchangeName;

    private String routingKey;

    QueueEnum(String queueName,String exchangeName,String routingKey){
        this.queueName=queueName;
        this.exchangeName=exchangeName;
        this.routingKey=routingKey;
    }

    public String getQueueName() {
        return queueName;
    }

    public String getExchangeName() {
        return exchangeName;
    }

    public String getRoutingKey() {
        return routingKey;
    }
}
