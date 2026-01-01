package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.dubbo.vo.SysConfigVO;

/**
 * @Description: 系统参数字典服务
 * @Author: PX
 * @Date: 2021/9/18 19:03
 */
public interface SysConfigDubboService {
    /**
     * 根据类型和key查询字典参数信息
     * @param paramType
     * @param paramKey
     * @return
     */
    SysConfigVO getInfoByTypeAndKey(String paramType, String paramKey);
}
