package com.yunjivip.cloud.ws.gateway.components;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.components.cache.CtCache;
import com.yunjivip.cloud.ws.gateway.components.factory.CtFactory;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.utils.AudioCodecUtil;
import io.netty.buffer.ByteBuf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * CT组件
 * <p>
 * Created by mike on 2025/04/25
 */
@Component
public class CtComponent {

    @Autowired
    private CtCache ctCache;
    @Autowired
    private CtFactory ctFactory;

    /**
     * 向第三方发送start报文
     **/
    public void start(WsApiCodeEnum action, CtRequest request, CtChannelSelectorVO vo) {
        ctFactory.route(vo.getTranslator()).startOrEnd(action, FlagEnum.START, request, vo);
    }

    /**
     * 向第三方发送doing, 处理api请求
     **/
    public void doing(WsApiCodeEnum action, CtRequest request) {
        CtChannelSelectorVO channelSelectVO = ctCache.getChannelSelectVO(request.getSid());
        ctFactory.route(channelSelectVO.getTranslator()).doing(action, request);
    }

    /**
     * 向第三方发送doing, 处理音频流
     **/
    public void doing(String sid, ByteBuf byteBuf) {
        CtChannelSelectorVO vo = ctCache.getChannelSelectVO(sid);
        AudioCodecUtil.decodeBytes(vo, byteBuf, bytes -> {
            ctFactory.route(vo.getTranslator()).doing(sid, bytes);
        });
    }

    /**
     * 向第三方发送end报文
     **/
    public void end(WsApiCodeEnum action, CtRequest request, CtChannelSelectorVO vo) {
        ctFactory.route(vo.getTranslator()).startOrEnd(action, FlagEnum.END, request, vo);
    }
}
