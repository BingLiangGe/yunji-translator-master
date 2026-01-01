package com.yunjivip.cloud.dubbo.service.auth;

/**
 * 获取百度token
 *
 * @author cyr
 * @date 2021/7/20
 */
public interface BaiduAuthService {
    /**
     * 获取百度token
     * @return
     */
    String getToken();
}