package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.ibm.IBMServer;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.starter.provider.ibm.factory.IBMClientFactory;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import com.yunjivip.cloud.ws.gateway.config.IBMProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/1
 */
@Slf4j
@Service
public class IBMShortAsrServiceImpl implements AsrService {
    @Autowired
    private AsrContext asrContext;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private IBMServer ibmServer;
    @Autowired
    private IBMProperty property;
    @Autowired
    private IBMClientFactory clientFactory;

    /**
     * @Author yang
     * @Description IBM ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            log.info("IBM短语音识别 START, action：{}, sid：{}, languageCode：{}", action, sid, vo.getFrom().getLanguageCode());
            asrContext.init(sid);
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            log.info("IBM短语音识别 END, action：{}, sid：{}, languageCode：{}", action, sid, vo.getFrom().getLanguageCode());
            byte[] audio = asrContext.getAudio(sid);
            long start = System.currentTimeMillis();
            String text = ibmServer.voiceToText(clientFactory.getToken(), property.getAsrHost(), vo.getFrom().getLanguageCode(), audio, vo.getFormat());
            long time = System.currentTimeMillis();
            log.info("IBM短语音识别耗时：{}/ms", (time - start));
            asrContext.invalidate(sid);
            if (StringUtils.isBlank(text)) {
                messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.IBM.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            } else {
                //messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.IBM.name(), (vo.getFrom().getLangId() == 122 ? text.replaceAll(" ", "") : text), time, true));
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        asrContext.add(sid, bytes);
    }
}
