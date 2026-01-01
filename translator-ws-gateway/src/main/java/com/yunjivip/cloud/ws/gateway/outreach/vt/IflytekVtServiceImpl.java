package com.yunjivip.cloud.ws.gateway.outreach.vt;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberBindDto;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberInitDto;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekRtsrSubscriber;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekRtsrSubscriberPool;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekRasrSubscriberInitDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekRtsrSubscriberStartDto;
import com.yunjivip.cloud.ws.gateway.config.IflytekRtsrProperty;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.vt.base.VTService;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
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
@RequiredArgsConstructor
public class IflytekVtServiceImpl implements VTService {

    @NonNull
    private final IflytekRtsrSubscriberPool iflytekRtsrSubscriberPool;
    @NonNull
    private final IflytekRtsrProperty iflytekProperty;
    @NonNull
    private final BusinessConsumer messageConsumer;

    /**
     * @Author yang
     * @Description 网优ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String seq, VtChannelSelectorVO vo) {

        if (FlagEnum.START.equals(flag)) {
            SubscriberInitDto subscriberInitDto = new IflytekRasrSubscriberInitDto()
                    .setLangId(vo.getVtFrom().getLangId())
                    .setTargetLangId(vo.getVtTo().getLangId())
                    .setLanguageCode(vo.getVtFrom().getLanguageCode())
                    .setTargetLanguageCode(vo.getVtTo().getLanguageCode())
                    .setApiKey(iflytekProperty.getApiKey())
                    .setAppId(iflytekProperty.getAppId())
                    .setMessageConsumer(messageConsumer);
            IflytekRtsrSubscriber subscriber = iflytekRtsrSubscriberPool.getSubscriber(seq, subscriberInitDto);
            // 绑定信息
            subscriber.bind(new SubscriberBindDto()
                    .setAction(action.name())
                    .setMode(TranslationModeEnum.VT.name())
                    .setSeq(seq)
            );
            log.info("科大讯飞 -> [RASR -> START] -> action:{}, sid:{}, language:{},{}", action, seq, JSON.toJSONString(vo), JSONObject.toJSONString(subscriber));
            subscriber.start(new IflytekRtsrSubscriberStartDto()
                    .setLangId(vo.getVtFrom().getLangId())
                    .setLanguageCode(vo.getVtFrom().getLanguageCode())
                    .setDialectCode(vo.getVtFrom().getDialectCode())
                    .setLimitSendThirdAsrStreamSize(iflytekProperty.getLimitSendThirdAsrStreamSize())
                    .setLimitSendThirdAsrStreamIntervalTime(iflytekProperty.getLimitSendThirdAsrStreamIntervalTime())
            );
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            IflytekRtsrSubscriber subscriber = iflytekRtsrSubscriberPool.getSubscriber(seq);
            if (Objects.isNull(subscriber)) {
                log.error("科大讯飞end失败，[RASR -> END] -> action:{}, sid:{},subscriber:{}", action, seq, JSONObject.toJSONString(subscriber));
                return;
            }
            log.info("科大讯飞end服务,[ASR -> END] -> action:{}, sid:{},subscriber:{}", action, seq, JSONObject.toJSONString(subscriber));
            subscriber.end();
        }
    }


    @Override
    public void doing(String seq, byte[] bytes) {
        IflytekRtsrSubscriber subscriber = iflytekRtsrSubscriberPool.getSubscriber(seq);
        if (null == subscriber) {
            log.error("科大讯飞订阅者获取失败,seq：{}", seq);
            return;
        }
        subscriber.send(bytes);
    }
}
