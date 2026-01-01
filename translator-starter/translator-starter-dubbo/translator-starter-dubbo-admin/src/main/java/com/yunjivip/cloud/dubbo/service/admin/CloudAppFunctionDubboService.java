package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudAppFunctionDubboService {

    /**
     * 根据Appid获取该APP所支持的所有功能列表
     * @return
     */
    List<CloudAppFunctionVO> getCurrentAppFunctionByAppid(Long appId);
}
