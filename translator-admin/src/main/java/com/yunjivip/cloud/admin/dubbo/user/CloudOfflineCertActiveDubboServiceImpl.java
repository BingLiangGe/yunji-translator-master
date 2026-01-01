package com.yunjivip.cloud.admin.dubbo.user;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.user.CloudOfflineCertActive;
import com.yunjivip.cloud.admin.service.CloudOfflineCertActiveService;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.dto.CloudOfflineCertACtiveDTO;
import com.yunjivip.cloud.dubbo.service.admin.CloudOfflineCertActiveDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;

/**
 * @author John
 * @since 2021/11/25 10:22
 */
@DubboService
public class CloudOfflineCertActiveDubboServiceImpl implements CloudOfflineCertActiveDubboService {

    @Autowired
    private CloudOfflineCertActiveService cloudOfflineCertActiveService;


    @Override
    public Integer count(String appId) {
        return cloudOfflineCertActiveService.count(Wrappers.<CloudOfflineCertActive>lambdaQuery().eq(CloudOfflineCertActive::getAppid, Long.valueOf(appId)));
    }

    @Override
    public CloudOfflineCertACtiveDTO getCert(String appId, String tag) {
        CloudOfflineCertActive offlineCertActive = cloudOfflineCertActiveService.getOne(Wrappers.<CloudOfflineCertActive>lambdaQuery()
                .eq(CloudOfflineCertActive::getAppid, Long.valueOf(appId))
                .eq(CloudOfflineCertActive::getTag, tag));
        if (offlineCertActive == null) return null;
        CloudOfflineCertACtiveDTO certDTO = BeanUtil.copyProperties(offlineCertActive, CloudOfflineCertACtiveDTO.class);
        // 更新乐观锁版本号
        offlineCertActive.setUpdateTime(LocalDateTime.now());
        cloudOfflineCertActiveService.updateById(offlineCertActive);
        return certDTO;
    }

    @Override
    public boolean saveCert(CloudOfflineCertACtiveDTO cloudOfflineCertACtiveDTO) {
        CloudOfflineCertActive cloudOfflineCertActive = new CloudOfflineCertActive();
        cloudOfflineCertActive.setId(SnowFlake.nextId());
        cloudOfflineCertActive.setAppid(cloudOfflineCertACtiveDTO.getAppId());
        cloudOfflineCertActive.setCert(cloudOfflineCertACtiveDTO.getCert());
        cloudOfflineCertActive.setTag(cloudOfflineCertACtiveDTO.getTag());
        cloudOfflineCertActive.setTimestamp(cloudOfflineCertACtiveDTO.getTimestamp());
        cloudOfflineCertActive.setCreateTime(LocalDateTime.now());
        return cloudOfflineCertActiveService.save(cloudOfflineCertActive);
    }
}
