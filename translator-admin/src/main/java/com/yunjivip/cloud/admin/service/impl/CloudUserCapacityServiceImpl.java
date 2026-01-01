package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudUserCapacityMapper;
import com.yunjivip.cloud.admin.model.sync.CloudUserCapacity;
import com.yunjivip.cloud.admin.service.CloudUserCapacityService;
import com.yunjivip.cloud.dubbo.vo.CloudUserCapacityInfoVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description: 用户网盘容量服务实现
 * @Author: PX
 * @Date: 2021/9/18 16:38
 */
@Service
public class CloudUserCapacityServiceImpl extends ServiceImpl<CloudUserCapacityMapper, CloudUserCapacity> implements CloudUserCapacityService {
    /**
     * 根据用户id和appId查询用户网盘容量详情
     * @param userId
     * @return
     */
    @Override
    public CloudUserCapacityInfoVO getUserCapacityByUIdAndAppId(String userId, Long appId) {
        return baseMapper.getUserCapacityByUIdAndAppId(userId, appId);
    }

    /**
     * 同步文件到网盘后扣除用户可用网盘容量
     * @param userId
     * @param fileSize
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductUserCapacity(String userId, Long appId, Long fileSize) {
        return baseMapper.deductUserCapacity(fileSize, userId, appId) > 0;
    }

    /**
     * 添加用户的可用网盘容量
     * @param userId
     * @param appId
     * @param fileSize
     * @return
     */
    @Override
    public boolean addUserCapacity(String userId, Long appId, Long fileSize) {
        return baseMapper.addUserCapacity(fileSize, userId, appId) > 0;
    }
}
