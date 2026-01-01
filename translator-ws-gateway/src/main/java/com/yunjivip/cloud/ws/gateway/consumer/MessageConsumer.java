package com.yunjivip.cloud.ws.gateway.consumer;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.ws.gateway.consumer.business.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 消息消费
 * @author: X-TAN
 * @date: 2021-05-11 10:51
 */
@Slf4j
@Component
public class MessageConsumer implements BusinessConsumer {
    @Autowired
    private AsrBusinessConsumer asrConsumer;
    @Autowired
    private TtBusinessConsumer ttConsumer;
    @Autowired
    private TtsBusinessConsumer ttsConsumer;
    @Autowired
    private AtBusinessConsumer atConsumer;
    @Autowired
    private AtsBusinessConsumer atsConsumer;
    @Autowired
    private SatsBusinessConsumer satsConsumer;
    @Autowired
    private MatsBusinessConsumer matsConsumer;
    @Autowired
    private LdBusinessConsumer ldBusinessConsumer;
    @Autowired
    private VTBusinessConsumer vtBusinessConsumer;
    @Autowired
    private CtBusinessConsumer ctBusinessConsumer;
    @Autowired
    private TsBusinessConsumer tsBusinessConsumer;


    @Override
    public void consumer(MessageInfo messageInfo) {
        try {
            WsApiCodeEnum action = WsApiCodeEnum.getAction(messageInfo.getAction());
            switch (action) {
                case ASR:
                    asrConsumer.consumer(messageInfo);
                    break;
                case TT:
                    ttConsumer.consumer(messageInfo);
                    break;
                case TTS:
                    ttsConsumer.consumer(messageInfo);
                    break;
                case AT:
                    atConsumer.consumer(messageInfo);
                    break;
                case ATS:
                    atsConsumer.consumer(messageInfo);
                    break;
                case SATS:
                    satsConsumer.consumer(messageInfo);
                    break;
                case MATS:
                    matsConsumer.consumer(messageInfo);
                    break;
                case LD:
                    ldBusinessConsumer.consumer(messageInfo);
                    break;
                case VT:
                    vtBusinessConsumer.consumer(messageInfo);
                    break;
                case CT:
                    ctBusinessConsumer.consumer(messageInfo);
                    break;
                case TS:
                    tsBusinessConsumer.consumer(messageInfo);
                    break;
                case UNKNOWN:
                default:
                    break;
            }
        } catch (Exception e) {
            log.error("消费者系统异常：{}", JSONObject.toJSONString(messageInfo), e);
        }
    }
}
