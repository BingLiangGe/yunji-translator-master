package com.yunjivip.cloud.ws.gateway.event.model;

import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.response.BaseResponse;
import lombok.Getter;
import lombok.Setter;

/**
 * ResponseEvent Ws响应事件
 * <p>
 * Created by mike on 2025/03/02
 *
 * @see Event
 */
@Getter
@Setter
public class ResponseEvent<REQUEST extends BaseRequest, RESPONSE extends BaseResponse> extends Event {

    private Session session;
    private REQUEST request;

    public ResponseEvent(RESPONSE response) {
        super(response);
    }

    @SuppressWarnings("unchecked")
    public void setRequest(BaseRequest request) {
        this.request = (REQUEST) request;
    }

    @SuppressWarnings("unchecked")
    public RESPONSE getResponse() {
        return (RESPONSE) getSource();
    }
}
