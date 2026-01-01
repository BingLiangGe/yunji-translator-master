package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.user.CloudAppInfoMapper;
import com.yunjivip.cloud.admin.mapper.user.CloudUserAppMapper;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import com.yunjivip.cloud.admin.service.CloudAppInfoService;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserAppPO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Service
public class CloudAppInfoServiceImpl extends ServiceImpl<CloudAppInfoMapper, CloudAppInfo> implements CloudAppInfoService {

    @Resource
    private CloudUserAppMapper cloudUserAppMapper;

    @Override
    public CloudAppInfoPO selectAppByUserIdAndAppId(Long userId, Long appId) {
        return cloudUserAppMapper.selectAppInfoByUserIdAndAppId(userId,appId);
    }
}
