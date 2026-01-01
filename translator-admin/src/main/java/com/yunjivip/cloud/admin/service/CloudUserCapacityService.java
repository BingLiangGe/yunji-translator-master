package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.CloudUserCapacity;
import com.yunjivip.cloud.dubbo.vo.CloudUserCapacityInfoVO;

/**
 * @Description: 用户网盘容量服务
 * @Author: PX
 * @Date: 2021/9/18 15:50
 */
public interface CloudUserCapacityService extends IService<CloudUserCapacity> {
    /**
     * 根据用户id和appId查询用户网盘容量详情
     * @param userId
     * @param appId
     * @return
     */
    CloudUserCapacityInfoVO getUserCapacityByUIdAndAppId(String userId, Long appId);

    /**
     * 同步文件到网盘后扣除用户可用网盘容量
     * @param userId
     * @param appId
     * @param fileSize
     * @return
     */
    boolean deductUserCapacity(String userId, Long appId, Long fileSize);

    /**
     * 添加用户的可用网盘容量
     * @param userId
     * @param appId
     * @param fileSize
     * @return
     */
    boolean addUserCapacity(String userId, Long appId, Long fileSize);
}
