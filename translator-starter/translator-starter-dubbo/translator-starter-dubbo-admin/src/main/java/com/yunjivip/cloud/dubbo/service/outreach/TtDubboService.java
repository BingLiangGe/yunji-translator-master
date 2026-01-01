package com.yunjivip.cloud.dubbo.service.outreach;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;

import java.util.List;

/**
 * 文本翻译服务实现
 *
 * @author: X-TAN
 * @date: 2021-05-13 13:41
 */
public interface TtDubboService {

    /**
     * http暂用
     *
     * @param sid
     * @param text
     * @param fromCode
     * @param toCode
     * @return
     */
    void ttBatch(String sid, List<String> text, String fromCode, String toCode);



    /**
     * ws用翻译接口
     *
     * @param action
     * @param sid
     * @param text
     * @param fromCode
     * @param toCode
     */
    void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode);
}
