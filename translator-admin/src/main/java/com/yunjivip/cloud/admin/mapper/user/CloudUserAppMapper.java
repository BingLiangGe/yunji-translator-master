package com.yunjivip.cloud.admin.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.user.CloudUserApp;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import org.apache.ibatis.annotations.Param;


/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
public interface CloudUserAppMapper extends BaseMapper<CloudUserApp> {


    /**
     * 根据用户ID 跟appId查询APP信息
     * @param userId
     * @param appId
     * @return
     */
    CloudAppInfoPO selectAppInfoByUserIdAndAppId(@Param("userId") Long userId, @Param("appId") Long appId);

}
