package com.yunjivip.cloud.admin.dubbo.trans;

import com.yunjivip.cloud.admin.service.trans.TransDeviceService;
import com.yunjivip.cloud.dubbo.service.trans.TransDeviceDubboService;
import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@DubboService
public class TransDeviceDubboServiceImpl implements TransDeviceDubboService {

    @Autowired
    private TransDeviceService transDeviceService;

    @Override
    public TransDeviceVO selectDeviceByTag(String tag) {
        return transDeviceService.getDeviceInfoByTag(tag);
    }
}
