package com.yunjivip.cloud.admin.dubbo;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.vsp.VspAppInfo;
import com.yunjivip.cloud.admin.service.VspAppInfoService;
import com.yunjivip.cloud.dubbo.service.admin.VspAppInfoDubboService;
import com.yunjivip.cloud.dubbo.vo.vsp.VspAppInfoVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 接入商app信息远程服务实现类
 *
 * @author: X-TAN
 * @date: 2021-05-25 11:11
 */
@Service
@DubboService
public class VspAppInfoDubboServiceImpl implements VspAppInfoDubboService {

    @Autowired
    private VspAppInfoService vspAppInfoService;

    @Override
    public VspAppInfoVO getAppInfoByBizId(String appBizId) {
        VspAppInfo one = vspAppInfoService.getOne(Wrappers.<VspAppInfo>lambdaQuery().eq(VspAppInfo::getAppBizId, appBizId));
        if (null == one) return null;
        VspAppInfoVO vo = new VspAppInfoVO();
        vo.setAppBizId(appBizId);
        vo.setAppKey(one.getAppKey());
        vo.setIvSecretKey(one.getIvSecretKey());
        vo.setVspId(one.getVspId());
        vo.setAppId(one.getAppId());
        return vo;
    }

}
