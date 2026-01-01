package com.yunjivip.cloud.ws.gateway.model.response;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2022/7/19
 */
@Data
public class LdResponse extends BaseResponse {

    private JSONArray data;

    private LdResponse() {
    }


    public LdResponse fail(ResponseStatus status) {
        this.setCode(status.value());
        this.setMsg(status.reasonZh());
        return this;
    }

    public LdResponse success(JSONArray data) {
        this.setData(data);
        return this;
    }

    public static LdResponse init(String sid, String seq) {
        LdResponse response = new LdResponse();
        response.setSeq(seq);
        response.setSid(sid);
        response.setAction(WsApiCodeEnum.LD);
        return response;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}
