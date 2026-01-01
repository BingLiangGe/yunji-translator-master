package com.yunjivip.cloud.dubbo.service.admin;

import com.yunjivip.cloud.dubbo.dto.CloudOfflineCertACtiveDTO;

/**
 * @author John
 * @since 2021/11/25 10:23
 */
public interface CloudOfflineCertActiveDubboService {
    /**
     * 离线鉴权
     * @param appId
     * @return
     */
    Integer count(String appId);

    /**
     * 获取鉴权文件
     */
    CloudOfflineCertACtiveDTO getCert(String appId, String tag);

    /**
     *
     * @param cloudOfflineCertACtiveDTO
     * @return
     */
    boolean saveCert(CloudOfflineCertACtiveDTO cloudOfflineCertACtiveDTO);
}
