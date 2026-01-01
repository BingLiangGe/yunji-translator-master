package com.yunjivip.cloud.admin.mapper.sync;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 11:16
 */
@Mapper
@Repository
public interface CloudUserAppInfoMapper extends BaseMapper<CloudAppInfo> {
    /**
     * 根据id查询app名称
     * @param appId
     * @return
     */
    @Select("select app_name from cloud_app_info where id = #{appId}")
    String getAppNameById(Long appId);
}
