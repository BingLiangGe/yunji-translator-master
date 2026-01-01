package com.yunjivip.cloud.api.outreach.model;

import com.alibaba.fastjson.JSON;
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
     * sid
     */
    private String sid;

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}
