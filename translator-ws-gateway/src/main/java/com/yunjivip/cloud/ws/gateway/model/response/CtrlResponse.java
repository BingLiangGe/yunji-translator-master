package com.yunjivip.cloud.ws.gateway.model.response;

import lombok.Getter;
import lombok.Setter;

/**
 * 控制消息 Response
 * <p>
 * Created by mike on 2025/05/14
 *
 * @see BaseResponse
 */
@Getter
@Setter
public class CtrlResponse extends BaseResponse {

    /**
     * 消息
     */
    private String message;
}
