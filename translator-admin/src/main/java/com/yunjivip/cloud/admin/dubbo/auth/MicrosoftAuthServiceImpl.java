package com.yunjivip.cloud.admin.dubbo.auth;

import com.yunjivip.cloud.dubbo.service.auth.MicrosoftAuthService;
import com.yunjivip.cloud.starter.provider.config.MicrosoftProperty;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取微软token
 *
 * @author cyr
 * @date 2021/7/20
 */
@Service
@DubboService
public class MicrosoftAuthServiceImpl implements MicrosoftAuthService {
    @Autowired
    private com.yunjivip.cloud.admin.auth.MicrosoftAuthService microsoftAuthService;

    @Override
    public String getToken() {
        return microsoftAuthService.getToken();
    }
}
