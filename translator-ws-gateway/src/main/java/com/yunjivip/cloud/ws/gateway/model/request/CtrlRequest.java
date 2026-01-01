package com.yunjivip.cloud.ws.gateway.model.request;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.response.CtrlResponse;
import lombok.Getter;
import lombok.Setter;

/**
 * 控制消息 Request
 * <p>
 * Created by mike on 2025/05/14
 *
 * @see BaseRequest
 */
@Getter
@Setter
public class CtrlRequest extends BaseRequest {
    /**
     * 消息
     */
    private String message;

    public CtrlResponse toResponse(String sid) {
        this.setSid(sid);
        CtrlResponse response = new CtrlResponse();
        response.setAction(WsApiCodeEnum.CTRL);
        response.setSeq(getSeq());
        response.setSid(sid);
        response.setMessage(getMessage());
        return response;
    }
}
