package com.yunjivip.cloud.api.factory;

import com.yunjivip.cloud.api.outreach.async.tt.*;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * tt翻译服务路由
 *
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

    /**
     * 根据翻译者路由具体的处理服务
     *
     * @param translator
     * @return
     */
    public TtService route(TranslatorNameEnum translator) {
        switch (translator) {
            case BAIDU:
                return  BaiduTtService;
            case GOOGLE:
                return googleTtService;
            case MICROSOFT:
                return microsoftTtService;
            case NIU:
                return niuTtService;
            case YOUDAO:
                return YouDaoTtService;
            default:
                throw new InnerException("暂不支持该翻译服务，translator:" + translator);
        }
    }

}
