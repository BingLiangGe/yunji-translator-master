package com.yunjivip.cloud.ws.gateway.model.request;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

/**
 * ws请求实体
 *
 * @author: X-TAN
 * @date: 2021-05-08 15:16
 */
@Data
public class BaseRequest {

    /**
     * 请求动作
     */
    private String action;

    /**
     * 请求唯一标记
     */
    private String seq;

    /**
     * 相当于sessionId
     */
    private String sid;

    /**
     * 动作标记
     */
    private String flag;

    /**
     * 业务类型code
     */
    protected String businessType;

    /**
     * 内部属性，用于传递获取值
     */
    @JSONField(serialize = false, deserialize = false)
    private final JSONObject attributes = new JSONObject();

    /**
     * 校验参数
     */
    public void validate() {
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

    @Override
    public String toString() {
        return toJSONString();
    }
}
