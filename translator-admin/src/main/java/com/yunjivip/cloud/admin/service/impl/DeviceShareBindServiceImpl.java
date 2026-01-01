package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.device.DeviceShareBindMapper;
import com.yunjivip.cloud.admin.model.device.DeviceShareBind;
import com.yunjivip.cloud.admin.service.DeviceShareBindService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 设备共享绑定详情 Service实现类
 * <p>
 * Created by mike on 2025/05/16
 *
 * @see ServiceImpl
 * @see DeviceShareBindService
 */
@Slf4j
@Service
public class DeviceShareBindServiceImpl extends ServiceImpl<DeviceShareBindMapper, DeviceShareBind> implements DeviceShareBindService {
}
