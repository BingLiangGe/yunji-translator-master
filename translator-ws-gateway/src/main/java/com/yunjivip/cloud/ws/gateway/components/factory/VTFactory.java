package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.ws.gateway.outreach.vt.IflytekVtServiceImpl;
import com.yunjivip.cloud.ws.gateway.outreach.vt.MicrosoftVTServiceImpl;
import com.yunjivip.cloud.ws.gateway.outreach.vt.base.VTService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * asr路由工厂
 *
 * @author: X-TAN
 * @date: 2021-05-10 19:41
 */
@Service
public class VTFactory {

    @Autowired
    private MicrosoftVTServiceImpl microsoftVTService;
    @Autowired
    private IflytekVtServiceImpl iflytekVtService;

    public VTService route(TranslatorNameEnum translator) {
        switch (translator){
            case IFLYTEK:
                return iflytekVtService;
            case MICROSOFT:
                return microsoftVTService;
        }
        return null;
    }
}
