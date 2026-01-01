package com.yunjivip.cloud.starter.provider.callback;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;

/**
 * @author snh  翻译ASR拾音回调
 * @description: TODO
 * @date 2021/10/27
 */
public interface TransAsrCallback {


    /**
     * 回调方法
     *
     * @param messageInfo 回调消息
     * @return
     */
    String callback(WsApiCodeEnum action, MessageInfo messageInfo);

}
