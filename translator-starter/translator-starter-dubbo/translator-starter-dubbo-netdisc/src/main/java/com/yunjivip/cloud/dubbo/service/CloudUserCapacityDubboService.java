package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.dubbo.dto.CloudUserCapacityAddDTO;
import com.yunjivip.cloud.dubbo.dto.CloudUserCapacityQueryDTO;
import com.yunjivip.cloud.dubbo.vo.CloudUserCapacityInfoVO;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/18 17:09
 */
public interface CloudUserCapacityDubboService {
    /**
     * 根据用户id和appId查询用户网盘容量详情
     * @param userId
     * @param appId
     * @return
     */
    CloudUserCapacityInfoVO getUserCapacityByUIdAndAppId(String userId, Long appId);

    /**
     * 保存用户初始网盘容量
     * @param userCapacityAddDTO
     * @return
     */
    boolean save(CloudUserCapacityAddDTO userCapacityAddDTO);

    /**
     * 查询用户网盘容量信息
     * @param userCapacityQueryDTO
     * @return
     */
    CloudUserCapacityInfoVO getCloudInfo(CloudUserCapacityQueryDTO userCapacityQueryDTO);
}
