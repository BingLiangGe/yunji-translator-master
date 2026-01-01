package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.user.CloudAppFunctionMapper;
import com.yunjivip.cloud.admin.model.user.CloudAppFunction;
import com.yunjivip.cloud.admin.service.CloudAppFunctionService;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@Service
public class CloudAppFunctionServiceImpl extends ServiceImpl<CloudAppFunctionMapper, CloudAppFunction> implements CloudAppFunctionService {

    @Autowired
    private CloudAppFunctionMapper cloudAppFunctionMapper;

    @Override
    public List<CloudAppFunctionVO> getCurrentAppFunctionByAppid(Long appId) {
        return cloudAppFunctionMapper.getAppFuncByAppid(appId);
    }
}
