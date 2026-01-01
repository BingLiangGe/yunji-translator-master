package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.SysConfigMapper;
import com.yunjivip.cloud.admin.model.sync.SysConfig;
import com.yunjivip.cloud.admin.service.SysConfigService;
import com.yunjivip.cloud.dubbo.vo.SysConfigVO;
import org.springframework.stereotype.Service;

/**
 * @Description: 系统参数字典服务实现
 * @Author: PX
 * @Date: 2021/9/18 17:05
 */
@Service
public class SysConfigServiceImpl extends ServiceImpl<SysConfigMapper, SysConfig> implements SysConfigService {
    /**
     * 根据类型和key查询字典参数信息
     * @param paramType
     * @param paramKey
     * @return
     */
    @Override
    public SysConfigVO getInfoByTypeAndKey(String paramType, String paramKey) {
        LambdaQueryWrapper<SysConfig> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysConfig::getParamType, paramType);
        queryWrapper.eq(SysConfig::getParamKey, paramKey);
        SysConfig sysConfig = baseMapper.selectOne(queryWrapper);
        if(sysConfig ==null){
            return null;
        }
        SysConfigVO sysConfigVO = SysConfigVO.builder().id(sysConfig.getId()).paramType(paramType)
                .paramKey(paramKey).paramValue(sysConfig.getParamValue())
                .description(sysConfig.getDescription()).build();
        return sysConfigVO;
    }
}
