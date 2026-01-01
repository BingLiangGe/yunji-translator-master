package com.yunjivip.cloud.ws.gateway.event.subscriber;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.event.SyncEventSubscriber;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.event.model.SessionEvent;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * WsApiPrivilegesCheckSubscriber ws-api权限检查器
 * <p>
 * Created by mike on 2025/03/03
 */
@Slf4j
@Order(-1)
@Component
public class WsApiPrivilegesCheckSubscriber implements SyncEventSubscriber<SessionEvent> {

    @Override
    public void accept(SessionEvent event) {
        if (event.isOnMessage() || event.isOnBinary()) {
            BaseRequest request = (BaseRequest) event.getArgs()[0];
            String businessType  = request.getBusinessType();
            if (businessType == null) {
                return;
            }
            Session session = event.getSession();
            // 设置当前请求业务类型到 session
            session.setAttribute(Session.BUSINESS_TYPE, businessType);
            // 检查业务类型是否可用
            JSONObject businessTypeUsages = session.getAttribute(Session.BUSINESS_TYPE_USAGES);
            if (MapUtil.isNotEmpty(businessTypeUsages)) {
                Boolean typeUsages = businessTypeUsages.getBoolean(businessType);
                log.debug("==> 检测业务是否可用. tag: {}, seq: {}, sid: {}。业务状态 --> {}: {}",
                        session.getTag(), request.getSeq(), request.getSid(), businessType, typeUsages);
                if (typeUsages == Boolean.FALSE) {
                    throw new BusinessException(ResponseStatus.PRIVILEGES_UNAVAILABLE);
                }
            }
        }
    }
}
