package com.yunjivip.cloud.ws.gateway.outreach.tts;

import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.annotation.TakeTimeLog;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.provider.newtranx.NewTranxServer;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.tts.base.TtsService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * @Author face
 * @Description 新译语音服务
 * @Date 2021/11/5
 **/
@Slf4j
@Component
@Description("新译语音服务业务")
public class NewTranxTtsServiceImpl implements TtsService {
    @Autowired
    private MessageConsumer messageConsumer;
    @Autowired
    private NewTranxServer newTranxServer;

    @Override
    @TakeTimeLog("新译TTS服务")
    public void textToVoice(WsApiCodeEnum action, String sid, String text, TtsChannelSelectorVO vo, Integer sound) {
        try {
            log.info("新译TTS服务入参数:{},{},{},{}", sid, action, JSON.toJSONString(vo), text);
            String from = vo.getTo().getLanguageCode();
            byte[] bytes = newTranxServer.tts(from, text);
            if (bytes == null) {
                MessageInfo messageInfo = MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.NEWTRANX.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh());
                messageConsumer.consumer(messageInfo);
            }
            this.saveFile(action, sid, bytes);
        } catch(Exception e) {
            log.error("新译TTS服务异常,{}", sid, e);
        }
    }

    /**
     * @Author face
     * @Description 保存翻译后的音频文件
     * @Date 2021/11/8
     **/
    @TakeTimeLog("保存翻译后的音频文件")
    private void saveFile(WsApiCodeEnum action, String sid, byte[] bytes) {
        try {
            long start = System.currentTimeMillis();
            String uuid = IdUtil.simpleUUID();
            InputStream inputStream = new ByteArrayInputStream(bytes);
            OSSClient ossClient = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
            ossClient.put(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE, uuid.concat(".mp3"), inputStream);
            String url = ossClient.url(OSSUrlGetRequestParams.builder().key(uuid.concat(".mp3")).folder(OSSFolderEnum.PHONETIC_SHORTHAND_VOICE).shutDown(true).build());
            if (StringUtils.isEmpty(url)) {
                log.error("新译TTS服务成功，但是保存音频文件失败:{},{}", sid, uuid);
                MessageInfo messageInfo = MessageInfo.fail(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.NEWTRANX.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh());
                messageConsumer.consumer(messageInfo);
            } else {
                MessageInfo messageInfo = MessageInfo.success(sid, action, TranslationModeEnum.TTS, TranslatorNameEnum.NEWTRANX.name(), start, url);
                messageConsumer.consumer(messageInfo);
            }
        } catch (Exception e) {
            log.error("保存翻译后的音频文件异常,{}", sid, e);
        }
    }


    @Override
    public void releaseConn(String sid) {
        log.info("新译释放连接");
    }
}
