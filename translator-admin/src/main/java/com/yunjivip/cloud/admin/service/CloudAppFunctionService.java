package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.user.CloudAppFunction;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudAppFunctionService extends IService<CloudAppFunction> {

    /**
     * 根据appId获取该APP支持的所有功能列表
     * @param appId
     * @return
     */
    List<CloudAppFunctionVO> getCurrentAppFunctionByAppid(Long appId);
}
