package com.yunjivip.cloud.ws.gateway.model.response;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 统一返回
 *
 * @author: X-TAN
 * @date: 2021-05-10 20:20
 */
@Data
public class BaseResponse implements Serializable {

    private WsApiCodeEnum action;

    private Integer code = ResponseStatus.OK.value();

    private String msg = ResponseStatus.OK.reasonZh();

    private String seq;

    /**
     * 序列id
     */
    private String sid;

    protected BaseResponse() {
    }

    @SuppressWarnings("unchecked")
    public <R extends BaseResponse> R copy() {
        return (R) BeanUtil.copyProperties(this, this.getClass());
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
