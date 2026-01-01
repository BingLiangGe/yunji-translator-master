package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberBindDto;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekAsrSubscriber;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekAsrSubscriberPool;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekAsrSubscriberStartDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekSubscriberInitDto;
import com.yunjivip.cloud.ws.gateway.config.IflytekProperty;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 网优ASR服务实现类
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:26
 */
@Slf4j
@Component
@AllArgsConstructor
public class IflytekAsrServiceImpl implements AsrService {

    private final IflytekAsrSubscriberPool iflytekAsrSubscriberPool;
    private final IflytekProperty iflytekProperty;
    private final BusinessConsumer messageConsumer;


    /**
     * @Author yang
     * @Description 网优ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            IflytekAsrSubscriber subscriber = iflytekAsrSubscriberPool.getSubscriber(sid, new IflytekSubscriberInitDto()
                    .setApiKey(iflytekProperty.getApiKey())
                    .setApiSecret(iflytekProperty.getApiSecret())
                    .setAppId(iflytekProperty.getAppId())
                    .setMessageConsumer(messageConsumer)
            );
            // 绑定信息
            subscriber.bind(new SubscriberBindDto()
                    .setAction(action.name())
                    .setSid(sid)
            );
            log.info("科大讯飞 -> [ASR -> START] -> action:{}, sid:{}, language:{},{}", action, sid, JSON.toJSONString(vo), JSONObject.toJSONString(subscriber));
            subscriber.start(new IflytekAsrSubscriberStartDto()
                    .setLanguageCode(vo.getFrom().getLanguageCode())
                    .setDialectCode(vo.getFrom().getDialectCode())
                    .setLangId(vo.getFrom().getLangId())
                    .setLimitSendThirdAsrStreamSize(iflytekProperty.getLimitSendThirdAsrStreamSize())
                    .setLimitSendThirdAsrStreamIntervalTime(iflytekProperty.getLimitSendThirdAsrStreamIntervalTime())
            );
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            IflytekAsrSubscriber subscriber = iflytekAsrSubscriberPool.getSubscriber(sid);
            if (Objects.isNull(subscriber)) {
                log.error("科大讯飞end失败，[ASR -> END] -> action:{}, sid:{},subscriber:{}", action, sid, JSONObject.toJSONString(subscriber));
                return;
            }
            log.info("科大讯飞end服务,[ASR -> END] -> action:{}, sid:{},subscriber:{}", action, sid, JSONObject.toJSONString(subscriber));
            subscriber.end();
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        IflytekAsrSubscriber subscriber = iflytekAsrSubscriberPool.getSubscriber(sid);
        if (null == subscriber) {
            log.error("科大讯飞订阅者获取失败,sid：{}", sid);
            return;
        }
        subscriber.send(bytes);
    }
}
