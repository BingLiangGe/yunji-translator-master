package com.yunjivip.cloud.ws.gateway.outreach.asr;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.AudioConvertUtil;
import com.yunjivip.cloud.dubbo.service.auth.BaiduAuthService;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.enums.AsrFileType;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiduAsrResponse;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import com.yunjivip.cloud.ws.gateway.config.BaiDuProperty;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class BaiDuAsrServiceImpl implements AsrService {

    @Autowired
    private AsrContext asrContext;
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private BaiDuProperty baiDuProperty;
    @DubboReference
    private BaiduAuthService baiduAuthService;
    @Autowired
    private BaiduServer baiduServer;

    /**
     * @Author yang
     * @Description 百度ASR服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String sid, AsrChannelSelectorVO vo) {
        if (FlagEnum.START.equals(flag)) {
            log.info("百度ASR服务[ASR -> START],action:{},sid:{},language:{}", action, sid, JSON.toJSONString(vo));
            asrContext.init(sid);
            return;
        }
        if (FlagEnum.END.equals(flag)) {
            log.info("百度ASR服务[ASR -> END],action:{},sid:{}", action, sid);
            byte[] audio = asrContext.getAudio(sid);
            audio = AudioConvertUtil.INSTANCE.formatConvert(audio, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.PCM, AudioRateEnum.RATE_16000);
            long time = System.currentTimeMillis();
            String text = null;
            try {
                text = baiduServer.voiceToText(baiDuProperty.getAsrHost(), baiduAuthService.getToken(), String.format("baidu-asr-%s", sid), vo.getFrom().getLanguageCode(), AsrFileType.PCM, audio);
            } catch(Exception e) {
                log.error("百度ASR服务[ASR],action:{},sid:{},异常:{}", action, sid, e);
            }
            if (StringUtils.isNotBlank(text)) {
                BaiduAsrResponse baiduAsrResponse = JSONObject.parseObject(text, BaiduAsrResponse.class);
                log.info("百度ASR服务[ASR],Result：{}", baiduAsrResponse);
                if (baiduAsrResponse != null && baiduAsrResponse.getErrNo() == 0) {
                    text = baiduAsrResponse.getResult().get(0);
                } else {
                    text = null;
                }
            }
            asrContext.invalidate(sid);
            if (StringUtils.isBlank(text)) {
                messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.BAIDU.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh()));
            } else {
                messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.ASR, TranslatorNameEnum.BAIDU.name(), time, text));
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        asrContext.add(sid, bytes);
    }
}
