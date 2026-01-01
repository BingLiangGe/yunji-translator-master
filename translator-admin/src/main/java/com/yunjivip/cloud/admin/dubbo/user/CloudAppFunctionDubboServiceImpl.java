package com.yunjivip.cloud.admin.dubbo.user;

import com.yunjivip.cloud.admin.service.CloudAppFunctionService;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppFunctionDubboService;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@DubboService
public class CloudAppFunctionDubboServiceImpl implements CloudAppFunctionDubboService {

    @Autowired
    private CloudAppFunctionService cloudAppFunctionService;

    @Override
    public List<CloudAppFunctionVO> getCurrentAppFunctionByAppid(Long appId) {
        if(appId==null){
            return null;
        }
        return cloudAppFunctionService.getCurrentAppFunctionByAppid(appId);
    }
}
