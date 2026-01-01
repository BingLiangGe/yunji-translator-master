package com.yunjivip.cloud.admin.dubbo.sync;

import com.yunjivip.cloud.admin.service.SysConfigService;
import com.yunjivip.cloud.dubbo.service.SysConfigDubboService;
import com.yunjivip.cloud.dubbo.vo.SysConfigVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 系统参数字典服务
 * @Author: PX
 * @Date: 2021/9/18 19:05
 */
@DubboService
public class SysConfigDubboServiceImpl implements SysConfigDubboService {
    @Autowired
    private SysConfigService sysConfigService;

    /**
     * 根据类型和key查询字典参数信息
     * @param paramType
     * @param paramKey
     * @return
     */
    @Override
    public SysConfigVO getInfoByTypeAndKey(String paramType, String paramKey) {
        return sysConfigService.getInfoByTypeAndKey(paramType, paramKey);
    }
}
