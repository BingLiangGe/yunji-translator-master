package com.yunjivip.cloud.ws.gateway.components;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.components.factory.VTFactory;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.utils.AudioCodecUtil;
import io.netty.buffer.ByteBuf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * asr组件
 */
@Component
public class VTComponent {
    @Autowired
    private VTCache vtCache;
    @Autowired
    private VTFactory vtFactory;

    /**
     * 向第三方发送start报文
     **/
    public void start(WsApiCodeEnum action, String seq, VtChannelSelectorVO vo) {
        vtFactory.route(vo.getTranslator()).startOrEnd(action, FlagEnum.START, seq, vo);
    }

    /**
     * 向第三方发送doing
     **/
    public void doing(String seq, ByteBuf byteBuf) {
        VtChannelSelectorVO vo = vtCache.getChannelSelectVO(seq);
        AudioCodecUtil.decodeBytes(vo, byteBuf, bytes -> {
            vtFactory.route(vo.getTranslator()).doing(seq, bytes);
        });
    }

    /**
     * 向第三方发送end报文
     **/
    public void end(WsApiCodeEnum action, FlagEnum flag, String seq, VtChannelSelectorVO vo) {
        vtFactory.route(vo.getTranslator()).startOrEnd(action, flag, seq, vo);
    }
}
