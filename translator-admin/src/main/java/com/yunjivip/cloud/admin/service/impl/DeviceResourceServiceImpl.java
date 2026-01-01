package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.device.DeviceResourceMapper;
import com.yunjivip.cloud.admin.model.device.DeviceResource;
import com.yunjivip.cloud.admin.service.DeviceResourceService;
import org.springframework.stereotype.Service;

/**
 * 设备资源 ServiceImpl
 * <p>
 * Created by mike on 2025/06/06
 *
 * @see ServiceImpl
 * @see DeviceResourceService
 */
@Service
@DS("yunguanjia")
public class DeviceResourceServiceImpl extends ServiceImpl<DeviceResourceMapper, DeviceResource> implements DeviceResourceService {
}
