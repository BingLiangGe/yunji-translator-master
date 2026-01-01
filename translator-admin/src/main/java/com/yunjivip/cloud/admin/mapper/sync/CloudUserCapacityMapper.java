package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.sync.CloudUserCapacity;
import com.yunjivip.cloud.dubbo.vo.CloudUserCapacityInfoVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/18 16:40
 */
@Mapper
@Repository
public interface CloudUserCapacityMapper extends BaseMapper<CloudUserCapacity> {
    /**
     * 根据用户id查询用户网盘容量详情
     * @param userId
     * @param appId
     * @return
     */
    CloudUserCapacityInfoVO getUserCapacityByUIdAndAppId(@Param("userId") String userId, @Param("appId") Long appId);

    /**
     * 同步文件到网盘后扣除用户可用网盘容量
     * @param fileSize
     * @param userId
     * @return
     */
    int deductUserCapacity(@Param("fileSize") Long fileSize, @Param("userId") String userId, @Param("appId") Long appId);

    /**
     * 添加用户的可用网盘容量
     * @param fileSize
     * @param userId
     * @param appId
     * @return
     */
    int addUserCapacity(@Param("fileSize") Long fileSize, @Param("userId") String userId, @Param("appId") Long appId);
}
