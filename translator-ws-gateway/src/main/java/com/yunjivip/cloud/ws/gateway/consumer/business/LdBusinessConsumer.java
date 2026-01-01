package com.yunjivip.cloud.ws.gateway.consumer.business;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.gson.Gson;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.LdCache;
import com.yunjivip.cloud.ws.gateway.model.response.LdResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author snh
 * @description: 语言检测消费者
 * @date 2022/7/19
 */
@Slf4j
@Component
public class LdBusinessConsumer implements BusinessConsumer {

    @Autowired
    private LdCache ldCache;

    private static final Gson gson = new Gson();

    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            log.info("语言检测消费者接收消息:{}", messageInfo);
            String sid = messageInfo.getSid();
            Session session = ldCache.getSession(sid);
            if (null == session) {
                log.error("语言检测消费者未找到对应的客户端推送管道,sid:{},消息：{}", sid, JSON.toJSONString(messageInfo));
                return;
            }
            LdResponse ldResponse = ldCache.getResponse(messageInfo.getSid());
            if (messageInfo.isSuccess()) {
                session.sendText(ldResponse.success(JSON.parseArray(messageInfo.getData())).toJSONString());
            } else {
                log.error("语言检测消费者接收消息失败，当前翻译sid:{},语言id：{},ldResponse:{}", sid, messageInfo.getChannelCode(), ldResponse);
                session.sendText(ldResponse.fail(ResponseStatus.LD_NOT_FOUND).toJSONString());
            }
        } catch(Exception e) {
            log.error("语言检测业务消费者异常:{}", JSONObject.toJSONString(messageInfo), e);
        } finally {
            ldCache.remove(messageInfo.getSid());
        }
    }
}
