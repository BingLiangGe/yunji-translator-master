package com.yunjivip.cloud.ws.gateway.handler;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.event.EventBus;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import com.yunjivip.cloud.ws.gateway.event.model.CtrlResponseEvent;
import com.yunjivip.cloud.ws.gateway.model.request.CtrlRequest;
import com.yunjivip.cloud.ws.gateway.model.response.CtrlResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 控制消息处理器，支持从 Session 缓存或消息体中获取绑定关系并发送指令
 */
@Slf4j
@Service
public class CtrlActionHandler implements ActionHandler {

    @Override
    public void messageHandler(Session session, String message) {
        CtrlRequest request = JSON.parseObject(message, CtrlRequest.class);
        checkParams(request);
        String sid = SnowFlake.nextStrId();

        DeviceShareBindInfoDTO bindInfo = session.getAttribute(Session.DEVICE_BIND_INFOS);
        if (log.isDebugEnabled()) {
            log.debug("控制消息, tag: {}, sessionId: {}，bindInfo: {}, request: {}",
                    session.getTag(), session.id().asLongText(), JSON.toJSONString(bindInfo), request);
        }
        CtrlResponse response = request.toResponse(sid);
        EventBus.publish(new CtrlResponseEvent(request, response, session));
        if (bindInfo != null) {
            bindInfo.getPushDeviceTags().forEach(tag -> {
                SessionCaches.getSessionMap(tag).forEach((sessionId, _session) -> {
                    _session.sendText(response.toString());
                });
            });
        }
    }

    @Override
    public void binaryHandler(String sid, byte[] bytes) {
        // 本场景不处理二进制消息
    }

    private void checkParams(CtrlRequest request) {
        Assert.check(StrUtil.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "seq不能为空");
        Assert.check(StrUtil.isBlank(request.getMessage()), ResponseStatus.BAD_REQUEST, "message不能为空");
    }
}
