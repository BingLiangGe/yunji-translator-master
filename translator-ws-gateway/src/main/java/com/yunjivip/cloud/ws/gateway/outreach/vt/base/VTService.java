package com.yunjivip.cloud.ws.gateway.outreach.vt.base;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

/**
 * vt接口类
 */
public interface VTService {

    /**
     * 发送asr开始请求或结束请求
     *
     * @param action 客户端请求业务标记
     * @param flag   开始或结束的标记
     */
    void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String seq, VtChannelSelectorVO vo);

    /**
     * 发送asr音频流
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
