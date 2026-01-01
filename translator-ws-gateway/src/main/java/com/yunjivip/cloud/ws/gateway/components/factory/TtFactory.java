package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.ws.gateway.outreach.tt.*;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * tt翻译服务路由
 * @author: X-TAN
 * @date: 2021-05-14 12:00
 */
@Service
public class TtFactory {

    @Autowired
    private NiuTtServiceImpl niuTtService;
    @Autowired
    private BaiDuTtServiceImpl BaiduTtService;
    @Autowired
    private GoogleTtServiceImpl googleTtService;
    @Autowired
    private MicrosoftTtServiceImpl microsoftTtService;
    @Autowired
    private YouDaoTtServiceImpl YouDaoTtService;
    @Autowired
    private NewTranxTtServiceImpl newTranxTtService;

    /**
     * 根据翻译者路由具体的处理服务
     */
    public TtService route(TranslatorNameEnum translator) {
        switch (translator) {
            case BAIDU:
                return BaiduTtService;
            case GOOGLE:
                return googleTtService;
            case MICROSOFT:
                return microsoftTtService;
            case NIU:
                return niuTtService;
            case YOUDAO:
                return YouDaoTtService;
            case NEWTRANX:
                return newTranxTtService;
            default:
                throw new InnerException("暂不支持TT翻译服务,translator:" + translator);
        }
    }

}
