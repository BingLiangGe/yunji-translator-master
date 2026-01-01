package com.yunjivip.cloud.api.outreach.async.asr;

import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;

/**
 * asr接口类
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:26
 */
public interface AsyncTransService {

    /**
     * 发送asr开始请求或结束请求
     * @param sid    请求唯一标识
     * @param vo     通道选择器结果
     */
    String send(WsApiCodeEnum action, String sid, AsyncChannelSelectorVO vo, ApiAuthEntity auth);


}
