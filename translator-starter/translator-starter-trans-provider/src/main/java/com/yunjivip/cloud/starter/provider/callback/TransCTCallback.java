package com.yunjivip.cloud.starter.provider.callback;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;

/**
 * 对话翻译回调
 * <p>
 * Created by mike on 2025/04/20
 */
public interface TransCTCallback {

    /**
     * 回调方法
     */
    void callback(WsApiCodeEnum action, MessageInfo messageInfo);
}
