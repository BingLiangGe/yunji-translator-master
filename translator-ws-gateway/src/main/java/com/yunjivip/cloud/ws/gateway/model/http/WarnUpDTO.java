package com.yunjivip.cloud.ws.gateway.model.http;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;

/**
 * @author Bright
 * @description: TODO
 * @date 2022/9/27
 */
@Data
public class WarnUpDTO {
    private WsApiCodeEnum action;

    private Integer from;

    private Integer to;
}
