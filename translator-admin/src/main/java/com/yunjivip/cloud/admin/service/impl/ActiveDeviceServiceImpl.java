package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.device.ActiveDeviceMapper;
import com.yunjivip.cloud.admin.model.device.ActiveDevice;
import com.yunjivip.cloud.admin.service.ActiveDeviceService;
import org.springframework.stereotype.Service;

/**
 * 激活设备 服务实现类
 * <p>
 * Created by mike on 2025/04/24
 *
 * @see ServiceImpl
 * @see ActiveDeviceService
 */
@Service
@DS("yunguanjia")
public class ActiveDeviceServiceImpl extends ServiceImpl<ActiveDeviceMapper, ActiveDevice> implements ActiveDeviceService {
}
