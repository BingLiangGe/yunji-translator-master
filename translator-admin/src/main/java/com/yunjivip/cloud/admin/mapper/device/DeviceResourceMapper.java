package com.yunjivip.cloud.admin.mapper.device;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yunjivip.cloud.admin.model.device.DeviceResource;

/**
 * 设备资源 Mapper
 * <p>
 * Created by mike on 2025/06/06
 *
 * @see BaseMapper
 */
@DS("yunguanjia")
public interface DeviceResourceMapper extends BaseMapper<DeviceResource> {
}
