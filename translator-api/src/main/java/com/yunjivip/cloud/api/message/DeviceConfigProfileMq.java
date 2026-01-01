package com.yunjivip.cloud.api.message;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.constants.MqConstants;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 设备个性化配置 MQ
 * <p>
 * Created by mike on 2025/05/27
 */
@Slf4j
@Component
public class DeviceConfigProfileMq {

    @Autowired
    private ConnectionFactory connectionFactory;
    private RabbitTemplate rabbitTemplate;

    @DubboReference
    private DeviceDubboService deviceDubboService;

    /**
     * 遍历声明交换机
     */
    @PostConstruct
    private void init() {
        // 声明交换机
        FanoutExchange exchange = new FanoutExchange(MqConstants.DEVICE_CONFIG_EXCHANGE, true, true);
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.declareExchange(exchange);
        // 创建独有的 rabbitTemplate 实例
        rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMandatory(true);
    }

    @Async
    public void sendConfig(String deviceTag) {
        if (deviceTag == null) return;
        try {
            JSONObject deviceConfig = deviceDubboService.getDeviceConfig(deviceTag);
            if (deviceConfig != null) {
                deviceConfig.put("tag", deviceTag);
                rabbitTemplate.convertAndSend(MqConstants.DEVICE_CONFIG_EXCHANGE,
                        MqConstants.DEVICE_CONFIG_EXCHANGE, deviceConfig.toString());
            }
        } catch (Exception e) {
            log.error("发送设备个性化配置MQ异常", e);
        }
    }
}
