package com.yunjivip.cloud.dubbo.service.trans;


import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
public interface TransDeviceDubboService {

    TransDeviceVO selectDeviceByTag(String tag);
}
