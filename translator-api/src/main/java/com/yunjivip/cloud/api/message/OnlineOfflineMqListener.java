package com.yunjivip.cloud.api.message;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.dubbo.service.device.DeviceShareDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * 设备在线离线消息监听
 * <p>
 * Created by mike on 2025/05/16
 */
@Slf4j
@Component
public class OnlineOfflineMqListener {

    private static final String NAME = "online-offline";

    @DubboReference
    private DeviceShareDubboService deviceShareDubboService;
    @Autowired
    private DeviceShareMqProducer deviceShareMqProducer;;

    @RabbitListener(bindings =
    @QueueBinding(value = @Queue, exchange = @Exchange(value = NAME, type = ExchangeTypes.FANOUT, autoDelete = Exchange.TRUE)))
    public void receiveMessage(@Payload String body) {
        if (StrUtil.isBlank(body)) return;
        JSONObject message = JSON.parseObject(body);
        log.info("接收设备在线离线消息 message: {}", message);

        // 处理设备共享
        handleDeviceShare(message);
    }

    private void handleDeviceShare(JSONObject message) {
        String tag = message.getString("tag");
        if (tag == null) return;
        String sessionId = message.getString("sessionId");
        boolean online = message.getBooleanValue("online");
        DeviceShareBindInfoDTO bindInfo = deviceShareDubboService.bindInfo(tag);
        // 更新设备绑定详情，在线信息
        deviceShareDubboService.updateOnline(tag, online);
        // 客户端离线，不发送绑定关系
        if (!online && StrUtil.equals("CLIENT_IDLE", message.getString("closeReason"))) {
            return;
        }
        // 设备在线，发送绑定关系到ws Session中保存
        deviceShareMqProducer.sendBindInfo(bindInfo, sessionId, online);
    }
}
