package com.yunjivip.cloud.ws.gateway.components;

import cn.hutool.core.util.ObjectUtil;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.po.record.TtsDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtsDictionaryDubboService;
import com.yunjivip.cloud.ws.gateway.components.factory.TtsFactory;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Tts组件
 */
@Slf4j
@Component
public class TtsComponent {
    @Autowired
    private TtsFactory ttsFactory;
    @Autowired
    private MessageConsumer messageConsumer;
    @DubboReference
    private TtsDictionaryDubboService ttsDictionaryDubboService;

    /**
     * @Author ethon
     * @Description TTS语音合成
     * 优先查找远程字典服务,如果未查找到对应的字典结果集,则调用第三方生成结果集，并保存为新的字典结果集
     * @Date 2023/10/9  5:28 PM
     **/
    public void textToVoice(WsApiCodeEnum action, TtsChannelSelectorVO vo, String sid, String text, Integer sound) {
        log.info("测试TTS语音合成vo:{}", vo);
        TtsDictionaryDubboPO po = null;
        //ttsDictionaryDubboService.findById(vo.getTo().getLangId(), text);
        if (ObjectUtil.isNotEmpty(po)) {
            MessageInfo success = MessageInfo.success(sid, action, TranslationModeEnum.TTS, po.getChannelCode(), 0, po.getUrl());
            success.setNewDictionary(false);
            messageConsumer.consumer(success);
            ttsFactory.route(vo.getTranslator()).releaseConn(sid);
        } else {
            ttsFactory.route(vo.getTranslator()).textToVoice(action, sid, text, vo, sound);
        }
    }

}
