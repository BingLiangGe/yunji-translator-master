package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.alibaba.fastjson.JSON;
import com.nimbusds.jose.util.ByteUtils;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.newtranx.asr.NewTranxAsr2Server;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/8
 */

@Slf4j
@Service
public class NewTranxAsrServiceImpl implements AsrService {
    @Autowired
    private AsrContext asrContext;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private NewTranxAsr2Server newTransAsrServer;

    /**
     * @Author yang
     * @Description 新译ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            log.info("新译 -> [ASR -> START] -> action:{}, sid:{}, language:{}", action, sid, JSON.toJSONString(vo));
            asrContext.init(sid);
            newTransAsrServer.start(action, sid, vo.getFrom().getLanguageCode(), this::callback);
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            log.info("新译 -> [ASR -> END] -> action:{}, sid:{}", action, sid);
            newTransAsrServer.end(sid);
            asrContext.invalidate(sid);
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        asrContext.add(sid, bytes);
        if (bytes.length < 5120) {
            byte[] audio = new byte[5120 - bytes.length];
            bytes = ByteUtils.concat(bytes, audio);
        }
        newTransAsrServer.voiceToText(sid, bytes);
    }

    public String callback(WsApiCodeEnum action, String sid, long time, String text, boolean isLast, boolean isSuccess) {
        log.info("新译 -> [ASR - Callback] -> action：{}, sid：{}, time:：{}, text：{}, isLast：{}", action, sid, time, text, isLast);
        if (isSuccess) {
            // messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.NEWTRANX.name(), text, time, isLast));
        } else {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.NEWTRANX.name(), text));
        }
        return text;
    }
}
