package com.yunjivip.cloud.ws.gateway.event.model;

import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.CtrlRequest;
import com.yunjivip.cloud.ws.gateway.model.response.CtrlResponse;
import lombok.Getter;

/**
 * CtrlResponseEvent ctrl响应 事件
 * <p>
 * Created by mike on 2025/04/20
 *
 * @see Event
 */
@Getter
public class CtrlResponseEvent extends ResponseEvent<CtrlRequest, CtrlResponse> {

    public CtrlResponseEvent(CtrlRequest request, CtrlResponse response, Session session) {
        super(response);
        setRequest(request);
        setSession(session);
    }
}
