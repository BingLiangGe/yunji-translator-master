package com.yunjivip.cloud.dubbo.service.device;

import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;

/**
 * 设备共享 Dubbo服务
 * <p>
 * Created by mike on 2025/05/16
 */
public interface DeviceShareDubboService {

    /**
     * 获取或创建配对码
     *
     * @param appId     应用ID
     * @param deviceTag 设备号
     */
    String getOrCreateCode(Long appId, String deviceTag);

    /**
     * 根据配对码绑定
     *
     * @param deviceTag 设备号
     * @param code      配对码
     */
    void bind(String deviceTag, String code);

    /**
     * 解绑设备
     *
     * @param deviceTag 设备号
     */
    void unbind(String deviceTag);

    /**
     * 查询绑定信息
     *
     * @param deviceTag 设备号
     */
    DeviceShareBindInfoDTO bindInfo(String deviceTag);

    /**
     * 更新设备在线状态
     *
     * @param deviceTag 设备号
     * @param online 在线或离线
     */
    void updateOnline(String deviceTag, boolean online);
}
