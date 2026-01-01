package com.yunjivip.cloud.admin.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.user.CloudAppFunction;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Mapper
@Repository
public interface CloudAppFunctionMapper extends BaseMapper<CloudAppFunction> {

    /**
     * 根据appId查询该APP支持的功能列表
     * @param appId
     * @return
     */
    List<CloudAppFunctionVO> getAppFuncByAppid(Long appId);

}
