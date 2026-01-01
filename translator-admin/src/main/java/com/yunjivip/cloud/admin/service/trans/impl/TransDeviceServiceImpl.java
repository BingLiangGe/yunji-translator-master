package com.yunjivip.cloud.admin.service.trans.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.yunjivip.cloud.admin.mapper.TransDeviceMapper;
import com.yunjivip.cloud.admin.service.trans.TransDeviceService;
import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 切换到trans数据库设备服务
 * @Author: PX
 * @Date: 2021/9/22 18:28
 */
@Service
@DS("trans")
public class TransDeviceServiceImpl implements TransDeviceService {
    @Autowired
    private TransDeviceMapper transDeviceMapper;

    /**
     * 根据设备标识查询设备信息
     * @param deviceTag
     * @return
     */
    @Override
    @DS("trans")
    public TransDeviceVO getDeviceInfoByTag(String deviceTag) {
        return transDeviceMapper.getDeviceInfoByTag(deviceTag);
    }
}
