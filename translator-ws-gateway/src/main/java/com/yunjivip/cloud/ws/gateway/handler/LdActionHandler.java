package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.LdCache;
import com.yunjivip.cloud.ws.gateway.model.request.LdRequest;
import com.yunjivip.cloud.ws.gateway.outreach.ld.MicrosoftLdServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: 语言检测
 * @date 2022/7/18
 */
@Service
public class LdActionHandler implements ActionHandler {
    @Autowired
    private LdCache ldCache;

    @Autowired
    private MicrosoftLdServiceImpl microsoftLdService;

    @Override
    public void messageHandler(Session session, String message) {
        LdRequest request = JSON.parseObject(message, LdRequest.class);
        if (ldCache.hasSeq(request.getSeq())) {
            throw new BusinessException(ResponseStatus.LOCKED);
        }
        String sid = SnowFlake.nextStrId();
        request.setSid(sid);
        ldCache.putSessionAndRequest(request, session);
        microsoftLdService.textToDetection(WsApiCodeEnum.LD, request.getFrom(), request.getTo(), sid, request.getTextlist());
    }

    @Override
    public void binaryHandler(String sid, byte[] bytes) {

    }
}
