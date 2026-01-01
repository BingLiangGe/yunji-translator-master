package com.yunjivip.cloud.ws.gateway.outreach.asr.base;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

/**
 * asr接口类
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:26
 */
public interface AsrService {

    /**
     * 发送asr开始请求或结束请求
     *
     * @param action 客户端请求业务标记
     * @param flag   开始或结束的标记
     * @param sid    请求唯一标识
     * @param vo     通道选择器结果
     */
    void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo);

    /**
     * 发送asr音频流
     *
     * @param sid   请求唯一标识
     * @param bytes 音频流数据
     */
    default void doing(String sid, byte[] bytes) {
    }

    /**
     * 发送asr音频流
     *
     * @param sid   请求唯一标识
     * @param byteBuf 音频流数据
     */
    default void doing(String sid, ByteBuf byteBuf) {
        doing(sid, ByteBufUtil.getBytes(byteBuf));
    }
}
