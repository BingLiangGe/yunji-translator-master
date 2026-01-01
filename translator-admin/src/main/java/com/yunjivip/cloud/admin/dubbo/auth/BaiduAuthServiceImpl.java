package com.yunjivip.cloud.admin.dubbo.auth;

import com.yunjivip.cloud.dubbo.service.auth.BaiduAuthService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 获取百度token
 *
 * @author cyr
 * @date 2021/7/20
 */
@Service
@DubboService
public class BaiduAuthServiceImpl implements BaiduAuthService {

    @Autowired
    private com.yunjivip.cloud.admin.auth.BaiduAuthService baiduAuthService;

    @Override
    public String getToken() {
        return baiduAuthService.getToken();
    }
}