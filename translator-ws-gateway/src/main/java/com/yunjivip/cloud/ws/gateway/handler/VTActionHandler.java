package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.event.EventBus;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.VTComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.event.model.VtStartOrEndEvent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelId;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * LT语音翻译处理服务
 */
@Slf4j
@Service
public class VTActionHandler implements ActionHandler {
    @Autowired
    private VTCache vtCache;
    @Autowired
    private VTComponent vtComponent;
    @Autowired
    private ChannelSelectorService channelSelectorService;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;

    /**
     * 语音翻译处理器开始和结束
     **/
    @Override
    public void messageHandler(Session session, String message) {
        VTRequest request = JSON.parseObject(message, VTRequest.class);
        request.setSid(request.getSeq());
        String seq = request.getSeq();
        String tag = session.getTag();
        ChannelId channelId = session.id();
        String sessionId = channelId.asLongText();
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        VtChannelSelectorVO channelSelectVO = vtCache.getChannelSelectVO(seq);
        if (FlagEnum.START.equals(flag)) {
            log.info("语音翻译处理器开始,seq:{},data:{}", seq, request.toJSONString());
            request.setStartTime(System.currentTimeMillis());
            vtCache.put(seq, session, request);
            if (channelSelectVO == null) {
                channelSelectVO = channelSelectorService.vtChannelSelector(request.getFrom(), request.getTo(), tag,
                        seq, request.getAsrFormat(), request.getTtsFormat(), request.getExtraParams(), session);
                vtCache.putChannel(seq, channelSelectVO);
            }
            request.setTranslator(channelSelectVO.getTranslator());
            vtComponent.start(WsApiCodeEnum.VT, seq, channelSelectVO);
            EventBus.publish(new VtStartOrEndEvent(request, flag));
        } else if (FlagEnum.END.equals(flag) || FlagEnum.VEND.equals(flag)) {
            log.info("语音翻译处理器结束,seq:{},data:{}", seq, request.toJSONString());
            VTRequest vtRequest = vtCache.getRequest(sessionId);
            if (ObjectUtils.isEmpty(vtRequest)) {
                return;
            }
            vtRequest.setFlag(request.getFlag());
            // 发送 vt 耗时给业务进行计费处理
//            if (vtRequest.getStartTime() != null && StringUtils.isNotBlank(vtRequest.getBusinessId()) && StringUtils.isNotBlank(vtRequest.getVtBusinessType())) {
//                // 分钟 不足一分钟按照一分钟结算
//                long minute = BigDecimal.valueOf(System.currentTimeMillis() - vtRequest.getStartTime()).divide(BigDecimal.valueOf(1000 * 60L), 0, RoundingMode.UP).longValue();
//                usageCollectionRabbitMq.vtUsageDurationPush(vtRequest.getVtBusinessType(), session, vtRequest.getBusinessId(), vtRequest.getFrom(), vtRequest.getTo(), channelSelectVO.getTranslator().name(), minute);
//            }
            channelSelectVO = vtCache.getChannelSelectVO(vtRequest.getSeq());
            vtComponent.end(WsApiCodeEnum.VT, flag, vtRequest.getSeq(), channelSelectVO);
            EventBus.publish(new VtStartOrEndEvent(vtRequest, flag));
        }
    }

    /**
     * 语音翻译处理器字节
     **/
    @Override
    public void binaryHandler(String sid, ByteBuf byteBuf) {
        vtComponent.doing(sid, byteBuf);
        vtCache.refresh(sid);
    }
}
