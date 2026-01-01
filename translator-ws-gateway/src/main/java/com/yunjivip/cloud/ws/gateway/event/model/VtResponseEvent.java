package com.yunjivip.cloud.ws.gateway.event.model;

import cn.hutool.extra.spring.SpringUtil;
import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.response.VTResponse;
import lombok.Getter;

/**
 * VTResponseEvent VT响应 事件
 * <p>
 * Created by mike on 2025/03/02
 *
 * @see Event
 */
@Getter
public class VtResponseEvent extends ResponseEvent<VTRequest, VTResponse> {

    public VtResponseEvent(VTResponse response) {
        super(response);
        VTCache vtCache = SpringUtil.getBean(VTCache.class);
        Session session = vtCache.getSession(response.getSeq());
        setSession(session);
        if (session != null) {
            setRequest(vtCache.getRequest(session.id().asLongText()));
        }
    }
}
