package com.yunjivip.cloud.ws.gateway.outreach.ld.base;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;

import java.util.List;

/**
 * @Author junk
 * @Description 文本语言检测
 * @Date 2023/12/31  13:58
 **/
public interface LdService {

    /**
     * 文本语言检测
     */
    void textToDetection(WsApiCodeEnum action, Integer from, Integer to, String seq, List<String> textList);
}
