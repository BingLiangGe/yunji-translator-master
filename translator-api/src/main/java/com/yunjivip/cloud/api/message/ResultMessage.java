package com.yunjivip.cloud.api.message;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/11
 */
@Data
public class ResultMessage implements Serializable {

    private Integer code;

    private String msg;

    private TransCallbackMessage data;

    private ResultMessage(){}

    public static ResultMessage success(TransCallbackMessage data){
        ResultMessage result=new ResultMessage();
        result.setCode(0);
        result.setMsg("成功");
        result.setData(data);
        return result;
    }

    public static ResultMessage fail(ResponseStatus response,TransCallbackMessage data){
        ResultMessage result=new ResultMessage();
        result.setCode(response.value());
        result.setMsg(response.reasonZh());
        result.setData(data);
        return result;
    }

    public static ResultMessage fail(Integer code,String msg,TransCallbackMessage data){
        ResultMessage result=new ResultMessage();
        result.setCode(code);
        result.setMsg(msg);
        result.setData(data);
        return result;
    }
}
