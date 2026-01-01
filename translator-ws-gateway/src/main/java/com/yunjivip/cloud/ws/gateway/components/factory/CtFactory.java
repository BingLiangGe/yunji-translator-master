package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.ws.gateway.outreach.ct.MicrosoftCtServiceImpl;
import com.yunjivip.cloud.ws.gateway.outreach.ct.base.CtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Ct 路由工厂
 * <p>
 * Created by mike on 2025/04/25
 */
@Component
public class CtFactory {

    @Autowired
    private MicrosoftCtServiceImpl microsoftCtService;

    public CtService route(TranslatorNameEnum translator) {
        switch (translator) {
            case MICROSOFT:
                return microsoftCtService;
            default:
                throw new RuntimeException("unknown translator: " + translator);
        }
    }
}
