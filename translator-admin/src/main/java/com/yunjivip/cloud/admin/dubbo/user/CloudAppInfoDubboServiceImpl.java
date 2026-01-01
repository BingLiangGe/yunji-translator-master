package com.yunjivip.cloud.admin.dubbo.user;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.yunjivip.cloud.admin.model.user.CloudAppInfo;
import com.yunjivip.cloud.admin.service.CloudAppInfoService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.RsaUtil;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.dto.CloudAppInfoDTO;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
@DubboService
public class CloudAppInfoDubboServiceImpl implements CloudAppInfoDubboService {

    @Autowired
    private CloudAppInfoService cloudUserAppInfoService;

    /**
     * 根据ID查询
     *
     * @param appId
     * @return
     */
    @Override
    public CloudAppInfoPO loadUserAppInfoById(Long userId, Long appId) {
        if (userId == null || appId == null) return null;
        CloudAppInfoPO appInfo = cloudUserAppInfoService.selectAppByUserIdAndAppId(userId, appId);
        //如果没有这个APP，或者APP被标记为删除
        if (appInfo == null || appInfo.getDeleteFlag() == 1) return null;
        return appInfo;
    }

    @Override
    public CloudAppInfoPO loadAppInfoById(Long appId) {
        if (appId == null) {
            return null;
        }
        CloudAppInfo appInfo = cloudUserAppInfoService.getById(appId);
        if(appInfo == null){
            return null;
        }
        return CloudAppInfoPO.builder()
                .id(appInfo.getId())
                .apiKey(appInfo.getApiKey())
                .apiSecretKey(appInfo.getApiSecretKey())
                .appName(appInfo.getAppName())
                .expireTime(appInfo.getExpireTime())
                .appDesc(appInfo.getAppDesc())
                .build();
    }

    @Override
    public CloudAppInfoPO cert(String appId) {
        if (appId == null) {
            return null;
        }
        CloudAppInfo appInfo = cloudUserAppInfoService.lambdaQuery()
                .eq(CloudAppInfo::getId, appId)
                .eq(CloudAppInfo::getSupportStatus, 1)
                .one();
        if (appInfo == null) return null;
        return CloudAppInfoPO.builder()
                .id(appInfo.getId())
                .apiKey(appInfo.getApiKey())
                .apiSecretKey(appInfo.getApiSecretKey())
                .supportCertNum(appInfo.getSupportCertNum())
                .appName(appInfo.getAppName())
                .appDesc(appInfo.getAppDesc())
                .expireTime(appInfo.getExpireTime())
                .build();
    }

    @Override
    public CloudAppInfoPO addAppInfo(CloudAppInfoDTO cloudAppInfoDTO) {
        CloudAppInfo cloudAppInfo = cloudUserAppInfoService.lambdaQuery()
                .eq(CloudAppInfo::getAppName, cloudAppInfoDTO.getAppName())
                .eq(CloudAppInfo::getSupportStatus, cloudAppInfoDTO.getSupportStatus())
                .one();
        if (cloudAppInfo != null) {
            // 暂不支持修改
            throw new BusinessException(ResponseStatus.CONFLICT);
        } else {
            cloudAppInfo = new CloudAppInfo();
            cloudAppInfo.setId(SnowFlake.nextId());
            if (cloudAppInfoDTO.getSupportStatus() == 1) { // 离线鉴权
                // 走RSA算法签名
                Map<String, String> map = RsaUtil.generateKey();
                cloudAppInfo.setApiKey(map.get(RsaUtil.PUBLIC_KEY));
                cloudAppInfo.setApiSecretKey(map.get(RsaUtil.PRIVATE_KEY));
                cloudAppInfo.setSupportCertNum(ObjectUtil.defaultIfNull(cloudAppInfoDTO.getSupportCertNum(), 1));
            } else {    // 在线鉴权
                // 走MD5算法签名
                cloudAppInfo.setApiKey(RandomUtil.randomString(32));
                cloudAppInfo.setApiSecretKey(RandomUtil.randomString(32));
            }
            cloudAppInfo.setAppName(cloudAppInfoDTO.getAppName());
            cloudAppInfo.setAppDesc(cloudAppInfoDTO.getAppDesc());
            cloudAppInfo.setSupportStatus(cloudAppInfoDTO.getSupportStatus());
            cloudAppInfo.setExpireTime(cloudAppInfoDTO.getExpireTime());
            cloudAppInfo.setCreateTime(LocalDateTime.now());
            cloudUserAppInfoService.save(cloudAppInfo);
            return BeanUtil.copyProperties(cloudAppInfo, CloudAppInfoPO.class, "apiSecretKey", "deleteFlag");
        }
    }

    /**
     * 实体转换PO
     *
     * @param info
     * @return
     */
    private CloudAppInfoPO parseToPO(CloudAppInfo info) {
        return CloudAppInfoPO.builder()
                .apiKey(info.getApiKey())
                .appDesc(info.getAppDesc())
                .apiSecretKey(info.getApiSecretKey())
                .appName(info.getAppName())
                .id(info.getId())
                .deleteFlag(info.getDeleteFlag())
                .build();
    }
}
