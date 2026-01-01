package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudUserAppInfoMapper;
import com.yunjivip.cloud.admin.mapper.user.CloudAppInfoMapper;
import com.yunjivip.cloud.admin.model.dto.SimpleAppInfoDTO;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import com.yunjivip.cloud.admin.service.CloudUserAppInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 11:15
 */
@Service
public class CloudUserAppInfoServiceImpl extends ServiceImpl<CloudUserAppInfoMapper, CloudAppInfo> implements CloudUserAppInfoService {

    @Autowired
    private CloudAppInfoMapper appInfoMapper;


    /**
     * 根据id查询app名称
     * @param appId
     * @return
     */
    @Override
    public String getAppNameById(Long appId) {
        return baseMapper.getAppNameById(appId);
    }


    @Override
    public List<SimpleAppInfoDTO> listSimpleApps() {
        // 调用 Mapper 接口自定义方法，从数据库中查询 appId 和 appName 两列
        List<SimpleAppInfoDTO> simpleApps = appInfoMapper.selectSimpleAppInfos();
        return simpleApps;
    }
}
