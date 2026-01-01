package com.yunjivip.cloud.admin.dubbo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.config.RegionConfig;
import com.yunjivip.cloud.admin.model.device.ActiveDevice;
import com.yunjivip.cloud.admin.model.device.Device;
import com.yunjivip.cloud.admin.model.device.DeviceResource;
import com.yunjivip.cloud.admin.service.ActiveDeviceService;
import com.yunjivip.cloud.admin.service.DeviceResourceService;
import com.yunjivip.cloud.admin.service.IDeviceService;
import com.yunjivip.cloud.admin.service.RegionConfigService;
import com.yunjivip.cloud.core.constants.DeviceConfigs;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;
import com.yunjivip.cloud.dubbo.po.device.DeviceResourcePO;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.dubbo.service.business.PersonalVoiceDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 设备 dubbo 接口
 *
 * @author: X-TAN
 * @date: 2024-09-10
 */
@Slf4j
@Service
@DubboService
public class DeviceDubboServiceImpl implements DeviceDubboService {

    @Autowired
    private IDeviceService deviceService;
    @Autowired
    private ActiveDeviceService activeDeviceService;
    @Autowired
    private DeviceResourceService deviceResourceService;
    @Autowired
    private RegionConfigService regionConfigService;
    @Autowired
    private PersonalVoiceDubboService personalVoiceDubboService;

    @Override
    public Boolean existsByDeviceTag(String deviceTag) {
        // 用 list 兼容不知道的历史数据，防止报错。
        List<Device> list = deviceService.list(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceTag));
        return CollectionUtil.isNotEmpty(list);
    }

    @Override
    public Integer getRegionId(String deviceTag) {
        return Optional.ofNullable(getByDeviceTag(deviceTag)).map(DeviceVo::getRegionId).orElse(null);
    }

    @Override
    public DeviceVo getByDeviceTag(String deviceTag) {
        List<Device> list = deviceService.list(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceTag));
        if (CollectionUtil.isNotEmpty(list)) {
            Device device = list.get(0);
            if (device != null) {
                DeviceVo deviceVo = BeanUtil.copyProperties(device, DeviceVo.class);
                ActiveDevice activeDevice = activeDeviceService.getById(deviceTag);
                if (activeDevice != null) {
                    deviceVo.setCanUse(activeDevice.getCanUse());
                }
                return deviceVo;
            }
        }
        return null;
    }

    @Override
    public JSONObject getDeviceConfig(String deviceTag) {
        JSONObject deviceConfig = new JSONObject();
        DeviceVo device = getByDeviceTag(deviceTag);
        if (device == null) {
            return deviceConfig;
        }
        // 渠道配置
        RegionConfig regionConfig = regionConfigService.getById(device.getRegionId());
        if (regionConfig != null) {
            deviceConfig.putAll(regionConfig.toJson());
        }
        // 设备配置
        deviceConfig.putAll(device.getConfigJsonObject());
        // 声音克隆配置
        PersonalVoicePO voicePO = personalVoiceDubboService.getEnabled(deviceTag);
        if (voicePO != null) {
            // 微软TTS 声音克隆个人声音配置ID
            JSONObject microsoftTtsConfig = voicePO.getProviderTtsConfig(TranslatorNameEnum.MICROSOFT);
            if (microsoftTtsConfig != null) {
                String speakerProfileId = microsoftTtsConfig.getString("speakerProfileId");
                deviceConfig.put(DeviceConfigs.microsoft_tts_speakerProfileId, speakerProfileId);
            }
        }
        return deviceConfig;
    }

    @Override
    public void updateDeviceConfig(String deviceTag, JSONObject configJson) {
        configJson = Optional.ofNullable(configJson).orElseGet(JSONObject::new);
        log.info("更新设备配置：deviceTag: {}, configJson: {}", deviceTag, configJson);
        deviceService.lambdaUpdate()
                .set(Device::getConfigJsonObject, configJson)
                .eq(Device::getTag, deviceTag)
                .update();
    }

    @Override
    public void setDeviceConfig(String deviceTag, String key, Object value) {
        deviceService.lambdaQuery()
                .eq(Device::getTag, deviceTag).oneOpt()
                .ifPresent(device -> {
                    JSONObject configJson = device.getConfigJsonObject().fluentPut(key, value);
                    log.info("更新设备配置：deviceTag: {}, configJson: {}", deviceTag, configJson);
                    deviceService.lambdaUpdate()
                            .set(Device::getConfigJson, configJson.toJSONString())
                            .eq(Device::getTag, deviceTag)
                            .update();
                });
    }

    @Override
    public void setDeviceConfigMap(String deviceTag, Map<String, ?> configMap) {
        deviceService.lambdaQuery()
                .eq(Device::getTag, deviceTag).oneOpt()
                .ifPresent(device -> {
                    JSONObject configJson = device.getConfigJsonObject().fluentPutAll(configMap);
                    log.info("更新设备配置：deviceTag: {}, configJson: {}", deviceTag, configJson);
                    deviceService.lambdaUpdate()
                            .set(Device::getConfigJson, configJson.toJSONString())
                            .eq(Device::getTag, deviceTag)
                            .update();
                });
    }

    @Override
    public Object getDeviceConfig(String deviceTag, String key) {
        return deviceService.lambdaQuery()
                .eq(Device::getTag, deviceTag)
                .oneOpt().map(device -> {
                    JSONObject configJson = device.getConfigJsonObject();
                    return configJson.get(key);
                }).orElse(null);
    }

    @Override
    public List<DeviceResourcePO> getResources(String deviceTag, DeviceResourcePO query) {
        query = Optional.ofNullable(query).orElseGet(DeviceResourcePO::new);
        Integer regionId = query.getRegionId() != null ? query.getRegionId() : getRegionId(deviceTag);
        if (regionId == null) {
            return Collections.emptyList();
        }
        return deviceResourceService.lambdaQuery()
                .eq(DeviceResource::getRegionId, regionId)
                .eq(DeviceResource::getResourceStatus, 1)
                .eq(Objects.nonNull(query.getType()), DeviceResource::getType, query.getType())
                .eq(Objects.nonNull(query.getHomeTag()), DeviceResource::getHomeTag, query.getHomeTag())
                .eq(StrUtil.isNotBlank(query.getLang()), DeviceResource::getLang, query.getLang())
                .eq(StrUtil.isNotBlank(query.getAppPackage()), DeviceResource::getAppPackage, query.getAppPackage())
                .eq(DeviceResource::getVersion, ObjectUtil.defaultIfNull(query.getVersion(), 1))
                .orderByAsc(DeviceResource::getSort)
                .list().stream()
                .map(it -> BeanUtil.copyProperties(it, DeviceResourcePO.class))
                .collect(Collectors.toList());
    }
}
