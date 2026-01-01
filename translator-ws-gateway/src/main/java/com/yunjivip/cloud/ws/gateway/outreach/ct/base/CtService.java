package com.yunjivip.cloud.ws.gateway.outreach.ct.base;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;

/**
 * Ct服务接口
 * <p>
 * Created by mike on 2025/04/25
 */
public interface CtService {

    /**
     * 发送开始请求或结束请求
     *
     * @param action 客户端请求业务标记
     * @param flag   开始或结束的标记
     */
    void startOrEnd(WsApiCodeEnum action, FlagEnum flag, CtRequest request, CtChannelSelectorVO vo);

    /**
     * 处理doing阶段 api相关处理
     */
    void doing(WsApiCodeEnum action, CtRequest request);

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
