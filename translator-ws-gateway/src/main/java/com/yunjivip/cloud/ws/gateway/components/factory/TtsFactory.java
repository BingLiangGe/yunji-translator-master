package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.ws.gateway.outreach.tts.*;
import com.yunjivip.cloud.ws.gateway.outreach.tts.base.TtsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * tt翻译服务路由
 * @author: X-TAN
 * @date: 2021-05-19 16:33
 */
@Service
public class TtsFactory {

    @Autowired
    private BaiDuTtsServiceImpl baiDuTtsService;
    @Autowired
    private YouDaoTtsServiceImpl youDaoTtsService;
    @Autowired
    private GoogleTtsServiceImpl googleTtsService;
    @Autowired
    private NewTranxTtsServiceImpl newTranxTtsService;
    @Autowired
    private MicrosoftTtsServiceImpl microsoftTtsService;

    /**
     * 根据翻译者路由具体的处理服务
     */
    public TtsService route(TranslatorNameEnum translator) {
        switch (translator) {
            case BAIDU:
                return baiDuTtsService;
            case GOOGLE:
                return googleTtsService;
            case MICROSOFT:
                return microsoftTtsService;
            case YOUDAO:
                return youDaoTtsService;
            case NEWTRANX:
                return newTranxTtsService;
            default:
                throw new InnerException("暂不支持TTS翻译服务,translator:" + translator);
        }
    }
}
