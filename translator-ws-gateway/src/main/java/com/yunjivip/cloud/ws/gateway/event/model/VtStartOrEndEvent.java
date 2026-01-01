package com.yunjivip.cloud.ws.gateway.event.model;

import cn.hutool.extra.spring.SpringUtil;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import lombok.Getter;

/**
 * VTStartOrEndEvent vt start 或 end 事件
 * <p>
 * Created by mike on 2025/03/02
 *
 * @see Event
 */
@Getter
public class VtStartOrEndEvent extends Event {

    private final Session session;
    private final FlagEnum flag;

    public VtStartOrEndEvent(VTRequest request, FlagEnum flag) {
        super(request);
        this.flag = flag;
        VTCache vtCache = SpringUtil.getBean(VTCache.class);
        this.session = vtCache.getSession(request.getSeq());
    }

    public VTRequest getRequest() {
        return (VTRequest) super.getSource();
    }
}
