package com.yunjivip.cloud.ws.gateway.event.model;

import cn.hutool.extra.spring.SpringUtil;
import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.SatsCache;
import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import lombok.Getter;

/**
 * SatsResponseEvent sats响应 事件
 * <p>
 * Created by mike on 2025/04/20
 *
 * @see Event
 */
@Getter
public class SatsResponseEvent extends ResponseEvent<SatsRequest, SatsResponse> {

    public SatsResponseEvent(SatsResponse response) {
        super(response);
        SatsCache satsCache = SpringUtil.getBean(SatsCache.class);
        Session session = satsCache.getSession(response.getSid());
        setSession(session);
        if (session != null) {
            setRequest(satsCache.getRequest(session.id().asLongText()));
        }
    }
}
