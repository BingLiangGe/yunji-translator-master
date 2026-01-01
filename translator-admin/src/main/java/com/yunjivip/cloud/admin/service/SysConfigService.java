package com.yunjivip.cloud.admin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yunjivip.cloud.admin.model.sync.SysConfig;
import com.yunjivip.cloud.dubbo.vo.SysConfigVO;

/**
 * @Description: 系统参数字典服务
 * @Author: PX
 * @Date: 2021/9/18 17:04
 */
public interface SysConfigService extends IService<SysConfig> {
    /**
     * 根据类型和key查询字典参数信息
     * @param paramType
     * @param paramKey
     * @return
     */
    SysConfigVO getInfoByTypeAndKey(String paramType, String paramKey);
}
