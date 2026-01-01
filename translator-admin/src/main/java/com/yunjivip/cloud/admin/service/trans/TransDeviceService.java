package com.yunjivip.cloud.admin.service.trans;
import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;

/**
 * @Description: 设备服务
 * @Author: PX
 * @Date: 2021/9/22 18:26
 */
public interface TransDeviceService {
    /**
     * 根据设备标识查询设备信息
     * @param deviceTag
     * @return
     */
    TransDeviceVO getDeviceInfoByTag(String deviceTag);
}
