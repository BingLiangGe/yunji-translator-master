package com.yunjivip.cloud.ws.gateway.event.subscriber;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.event.EventBean;
import com.yunjivip.cloud.core.event.EventSubscriber;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.components.mq.AbstractRabbitMq;
import com.yunjivip.cloud.ws.gateway.config.EventSubscribeProperty;
import com.yunjivip.cloud.ws.gateway.event.model.SessionEvent;
import com.yunjivip.cloud.ws.gateway.event.model.VtResponseEvent;
import com.yunjivip.cloud.ws.gateway.model.response.VTResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * VTEventSubscriber VT事件订阅
 * <p>
 * Created by mike on 2025/03/03
 */
@Slf4j
@Component
public class VtEventSubscriber extends AbstractRabbitMq {

    private static final String EVENT_EXCHANGE = "vt-event"; // vt事件exchange
    private static final String EVENT_RESPONSE_KEY = "response"; // 响应数据
    private static final String EVENT_CLOSE_KEY = "close"; // session关闭
    @Autowired
    private VTCache vtCache;
    @Autowired
    private EventSubscribeProperty subscribeProperty;

    public VtEventSubscriber() {
        super(ExchangeTypes.FANOUT, EVENT_EXCHANGE);
    }

    @EventBean(SessionEvent.class)
    EventSubscriber<SessionEvent> sessionClose_vt() {
        return event -> {
            if (event.isOnClose() && subscribeProperty.containsBusinessType(
                    WsApiCodeEnum.VT, event.getSession().getBusinessType())) {
                JSONObject message = new JSONObject();
                message.put("tag", event.getSession().getTag()); // mq发消息，表示ws连接已断开
                sendMessage(EVENT_CLOSE_KEY, message, Duration.ofMinutes(1));
            }
        };
    }

    @EventBean(VtResponseEvent.class)
    EventSubscriber<VtResponseEvent> vtResponse_event() {
        return event -> {
            if (subscribeProperty.containsBusinessType(WsApiCodeEnum.VT, event.getRequest().getBusinessType())) {
                VTResponse response = event.getResponse();
                VtChannelSelectorVO channelSelectVO = vtCache.getChannelSelectVO(response.getSeq());
                Map<Integer, TransLangSupportVO> langMap = Stream.of(channelSelectVO.getVtFrom(), channelSelectVO.getVtTo())
                        .collect(Collectors.toMap(TransLangSupportVO::getLangId, Function.identity()));

                JSONObject message = (JSONObject) JSON.toJSON(response);
                message.put("tag", event.getSession().getTag());
                JSONObject result = message.getJSONObject("result");
                TransLangSupportVO fromLang = langMap.get(response.getResult().getSourceLangId());
                TransLangSupportVO toLang = langMap.get(response.getResult().getTranslationLangId());
                if (fromLang != null) {
                    result.put("sourceLangName", fromLang.getLanguageNameZh());
                    result.put("sourceLangCode", fromLang.getLanguageCode());
                }
                if (toLang != null) {
                    result.put("translationLangName", toLang.getLanguageNameZh());
                    result.put("translationLangCode", toLang.getLanguageCode());
                }
                // 发消息给业务服务进行处理
                sendMessage(EVENT_RESPONSE_KEY, message, Duration.ofMinutes(1));
            }
        };
    }
}
