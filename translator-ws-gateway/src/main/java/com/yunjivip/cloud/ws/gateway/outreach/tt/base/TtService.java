package com.yunjivip.cloud.ws.gateway.outreach.tt.base;

import com.yunjivip.cloud.core.annotation.TransMonitorLog;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;

import java.net.SocketTimeoutException;

/**
 * 文本翻译服务实现
 *
 * @author: X-TAN
 * @date: 2021-05-13 13:41
 */
public interface TtService {

    /**
     * 异步翻译
     *
     * @param action
     * @param sid
     * @param text
     * @param fromCode
     * @param toCode
     */
    void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode);

    /**
     * 同步翻译
     *
     * @param action   请求动作
     * @param sid      sessionId
     * @param text     需要翻译的文本
     * @param fromCode 源语言Code
     * @param toCode   目标语言Code
     * @return
     */
    String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode);
}
