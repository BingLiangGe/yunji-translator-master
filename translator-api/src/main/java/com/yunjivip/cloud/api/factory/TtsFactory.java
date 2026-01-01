package com.yunjivip.cloud.api.factory;

import com.yunjivip.cloud.api.outreach.async.tts.MicrosoftTtsServiceImpl;
import com.yunjivip.cloud.api.outreach.async.tts.TtsService;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * 服务路由
 * <p>
 * Created by mike on 2025/04/19
 */
@Service
public class TtsFactory {

    @Autowired
    private MicrosoftTtsServiceImpl microsoftTtsService;

    /**
     * 根据翻译者路由具体的处理服务
     *
     * @param translator
     * @return
     */
    public TtsService route(TranslatorNameEnum translator) {
        switch (translator) {
            case MICROSOFT:
                return microsoftTtsService;
            default:
                throw new InnerException("暂不支持该翻译服务，translator:" + translator);
        }
    }

}
