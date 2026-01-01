package com.yunjivip.cloud.starter.provider.callback;

import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVTResultDto;

/**
 * @author snh  翻译ASR拾音回调
 * @description: TODO
 * @date 2021/10/27
 */
public interface TransVTCallback {


    /**
     * 回调方法
     */
    void callback(String sid, MicrosoftVTResultDto dto, boolean isLast, Boolean isDisconnect);

}
