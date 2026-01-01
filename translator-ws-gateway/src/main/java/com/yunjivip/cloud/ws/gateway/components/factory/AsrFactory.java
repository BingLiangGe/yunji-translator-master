package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.ws.gateway.outreach.asr.*;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * asr路由工厂
 * @author: X-TAN
 * @date: 2021-05-10 19:41
 */
@Service
public class AsrFactory {
    @Autowired
    private BaiDuAsrServiceImpl baiDuAsrService;
    @Autowired
    private GoogleAsrServiceImpl googleAsrService;
    @Autowired
    private YouDaoAsrServiceImpl youDaoAsrService;
    @Autowired
    private NewTranxAsrServiceImpl newTranxAsrService;
    @Autowired
    private IBMShortAsrServiceImpl ibmShortAsrService;
    @Autowired
    private MicrosoftAsrServiceImpl microsoftAsrService;
    @Autowired
    private IflytekAsrServiceImpl iflytekAsrService;

    /**
     * 根据翻译者路由具体的处理服务
     */
    public AsrService route(TranslatorNameEnum translator) {
        switch (translator) {
            case BAIDU:
                return baiDuAsrService;
            case GOOGLE:
                return googleAsrService;
            case MICROSOFT:
                return microsoftAsrService;
            case YOUDAO:
                return youDaoAsrService;
            case NEWTRANX:
                return newTranxAsrService;
            case IBM:
                return ibmShortAsrService;
            case IFLYTEK:
                return iflytekAsrService;
            default:
                throw new InnerException("暂不支持ATS翻译服务,translator:" + translator);
        }
    }
}
