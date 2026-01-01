package com.yunjivip.cloud.starter.provider.callback;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;

/**
 * @author snh  翻译ASR拾音回调
 * @description: TODO
 * @date 2021/10/27
 */
public interface NewTransAsrCallback {



    /**
     * 回调方法
     * @param action    动作
     * @param sid       sid
     * @param time      时间
     * @param text      识别文本
     * @return
     */
    String callback(WsApiCodeEnum action, String sid, long time, String text, boolean isLast, boolean isSuccess);

}
