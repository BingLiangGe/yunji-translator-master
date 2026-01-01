package com.yunjivip.cloud.admin.dubbo.sync;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import com.yunjivip.cloud.admin.service.CloudUserAppInfoService;
import com.yunjivip.cloud.dubbo.service.CloudUserAppInfoDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 11:13
 */
@DubboService
public class CloudUserAppInfoDubboServiceImpl implements CloudUserAppInfoDubboService {
    @Autowired
    private CloudUserAppInfoService userAppInfoService;

    /**
     * 校验appid是否存在
     * @param appId
     * @return
     */
    @Override
    public boolean checkAppIdExist(Long appId) {
        return userAppInfoService.count(Wrappers.<CloudAppInfo>lambdaQuery().eq(CloudAppInfo::getId, appId)) > 0;
    }

    /**
     * 根据id查询app名称
     * @param appId
     * @return
     */
    @Override
    public String getAppNameById(Long appId) {
        return userAppInfoService.getAppNameById(appId);
    }
}
