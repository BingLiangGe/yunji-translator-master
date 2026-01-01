package com.yunjivip.cloud.admin.dubbo.sync;

import com.yunjivip.cloud.admin.model.sync.CloudUserCapacity;
import com.yunjivip.cloud.admin.service.CloudUserCapacityService;
import com.yunjivip.cloud.dubbo.dto.CloudUserCapacityAddDTO;
import com.yunjivip.cloud.dubbo.dto.CloudUserCapacityQueryDTO;
import com.yunjivip.cloud.dubbo.service.CloudUserCapacityDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudUserCapacityInfoVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/18 17:11
 */
@DubboService
public class CloudUserCapacityDubboServiceImpl implements CloudUserCapacityDubboService {
    @Autowired
    private CloudUserCapacityService userCapacityService;

    /**
     * 根据用户id和appId查询用户网盘容量详情
     * @param userId
     * @param appId
     * @return
     */
    @Override
    public CloudUserCapacityInfoVO getUserCapacityByUIdAndAppId(String userId, Long appId) {
        return userCapacityService.getUserCapacityByUIdAndAppId(userId, appId);
    }

    /**
     * 保存用户初始网盘容量
     * @param userCapacityAddDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(CloudUserCapacityAddDTO userCapacityAddDTO) {
        CloudUserCapacity cloudUserCapacity = CloudUserCapacity.builder()
                .userId(userCapacityAddDTO.getUserId()).appId(userCapacityAddDTO.getAppId())
                .usableCapacity(userCapacityAddDTO.getUsableCapacity()).totalCapacity(userCapacityAddDTO.getTotalCapacity())
                .haveUsedCapacity(userCapacityAddDTO.getHaveUsedCapacity()).build();
        return userCapacityService.save(cloudUserCapacity);
    }

    /**
     * 查询用户网盘容量信息
     * @param userCapacityQueryDTO
     * @return
     */
    @Override
    public CloudUserCapacityInfoVO getCloudInfo(CloudUserCapacityQueryDTO userCapacityQueryDTO) {
        return userCapacityService.getUserCapacityByUIdAndAppId(userCapacityQueryDTO.getUserId(), userCapacityQueryDTO.getAppId());
    }
}
