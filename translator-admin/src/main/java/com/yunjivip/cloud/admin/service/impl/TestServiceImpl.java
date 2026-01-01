package com.yunjivip.cloud.admin.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.cache.CacheInit;
import com.yunjivip.cloud.admin.mapper.device.ActiveDeviceMapper;
import com.yunjivip.cloud.admin.mapper.device.DeviceMapper;
import com.yunjivip.cloud.admin.mapper.language.*;
import com.yunjivip.cloud.admin.mapper.user.CloudAppInfoMapper;
import com.yunjivip.cloud.admin.mapper.user.CloudUserMapper;
import com.yunjivip.cloud.admin.model.device.ActiveDevice;
import com.yunjivip.cloud.admin.model.device.Device;
import com.yunjivip.cloud.admin.model.dto.SimpleAppInfoDTO;
import com.yunjivip.cloud.admin.model.trans.language.TransLangBaiDu;
import com.yunjivip.cloud.admin.model.trans.language.TransLangNiu;
import com.yunjivip.cloud.admin.model.user.CloudOfflineCertActive;
import com.yunjivip.cloud.admin.model.vo.DeviceInStorageVO;
import com.yunjivip.cloud.admin.property.BaiDuProperty;
import com.yunjivip.cloud.admin.property.NiuProperty;
import com.yunjivip.cloud.admin.service.ActiveDeviceService;
import com.yunjivip.cloud.admin.service.CloudOfflineCertActiveService;
import com.yunjivip.cloud.admin.service.IDeviceService;
import com.yunjivip.cloud.admin.service.TestService;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/19
 */
@Service
@Slf4j
public class TestServiceImpl implements TestService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private CacheInit cacheInit;

    @Autowired
    private TransLangBaiDuMapper baiDuMapper;

    @Autowired
    private TransLangNiuMapper niuMapper;

    @Autowired
    private TransLangGoogleMapper googleMapper;

    @Autowired
    private TransLangMicrosoftMapper microsoftMapper;

    @Autowired
    private TransLangNewTranxMapper newTranxMapper;

    @Autowired
    private BaiduServer baiduServer;
    @Autowired
    private BaiDuProperty baiDuProperty;

    @Autowired
    private NiuTranslationService niuTranslationService;

    @Autowired
    private NiuProperty niuProperty;

    @Autowired
    private DeviceMapper deviceMapper;

    @Autowired
    private ActiveDeviceMapper activeDeviceMapper;

    @Autowired
    private CloudAppInfoMapper cloudAppInfoMapper;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private ActiveDeviceService activeDeviceService;

    @DubboReference
    private CloudAppInfoDubboService cloudAppInfoDubboService;

    @Autowired
    private CloudUserMapper userMapper;

    @DubboReference
    private CloudUserDubboService cloudUserDubboService;

    @Autowired
    private CloudOfflineCertActiveService cloudOfflineCertActiveService;

    @Override
    public JSONArray baiduLanguageTest(String text) {
        List<TransLangBaiDu> baiduLangs = baiDuMapper.selectList(null);
        Map<String, TransLangSupportVO> ttSupportMap = getTT(baiduLangs, TranslatorNameEnum.BAIDU);
        Set<String> keySet = ttSupportMap.keySet();
        TransLangSupportVO zh = ttSupportMap.remove("26");
        JSONArray notSupportArray = new JSONArray();
        for (String key : keySet) {
            BaiDuTTRequest request = BaiDuTTRequest.builder()
                    .appId(baiDuProperty.getTtApiKey())
                    .securityKey(baiDuProperty.getTtSecretKey())
                    .host(baiDuProperty.getTtHost())
                    .text(text)
                    .sourcesLanguageCode(zh.getLanguageCode())
                    .targetLanguageCode(ttSupportMap.get(key).getLanguageCode())
                    .build();
            try {
                String result = baiduServer.textToText(request);
                JSONObject resultJson = JSONObject.parseObject(result);
                if (52000 != resultJson.getInteger("error_code")) {
                    notSupportArray.add(key);
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return notSupportArray;
    }

    @Override
    public JSONArray niuLanguageTest(String text) {
        List<TransLangNiu> niuLangs = niuMapper.selectList(null);
        Map<String, TransLangSupportVO> ttSupportMap = getTT(niuLangs, TranslatorNameEnum.NIU);
        Set<String> keySet = ttSupportMap.keySet();
        TransLangSupportVO zh = ttSupportMap.remove("26");
        JSONArray notSupportArray = new JSONArray();
        for (String key : keySet) {
            try {
                NiuTtRequest request = NiuTtRequest.builder(zh.getLanguageCode(), ttSupportMap.get(key).getLanguageCode(), niuProperty.getHost(), niuProperty.getApiKey());
                ProviderTtResponse translation = niuTranslationService.translation(request, text);
                if (!translation.isSuccess()) {
                    notSupportArray.add(key);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return notSupportArray;
    }

    @Override
    public JSONArray microsoftLanguageTest(String text) {
        return null;
    }

    @Override
    public JSONArray googleLanguageTest(String text) {
        return null;
    }

    @Override
    public JSONArray newTranxLanguageTest(String text) {
        return null;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    @DS("yunguanjia")
    public JSONArray upsertDeviceChannel(DeviceInStorageVO vo) {


        List<String> messages = new ArrayList<>();
        // 必填参数
        String deviceTag = vo.getDeviceTag();
        Integer regionId   = vo.getRegionId();
        String remark      = vo.getRemark();
        Long appId         = vo.getAppId();

        // 1. 非空校验——渠道ID以及DeviceTag 必填
        validateInput(deviceTag, regionId, appId, messages);
        if (!messages.isEmpty()) {
            // 如果有校验失败信息，直接返回
            JSONObject errorObj = new JSONObject();
            errorObj.put("message", String.join("；", messages));
            errorObj.put("deviceTag", deviceTag);
            errorObj.put("regionId", regionId);
            errorObj.put("appId", appId);
            return new JSONArray().fluentAdd(errorObj);
        }

        // 2. 查询设备
        LambdaQueryWrapper<Device> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Device::getTag, deviceTag);
        Device device = deviceService.getOne(queryWrapper);

        // 3. 根据是否存在执行入库或更新
        if (device == null) {
            insertDeviceAndActivation(deviceTag, remark, regionId, messages);
        } else {
            updateDeviceAndActivation(deviceTag, remark, regionId, device, messages);
        }
        // 4. 处理 app 和 user 信息
        Long userId = handleAppAndUserInfo(appId, deviceTag, messages);

        clearRedisCache(appId, userId, messages);

        // 5. 重新查询最新设备状态
        Device finalDevice = deviceService.getOne(
                new LambdaQueryWrapper<Device>()
                        .eq(Device::getTag, deviceTag)
        );

        // 6. 组装返回
        JSONObject resultObj = new JSONObject();
        resultObj.put("message", String.join("；", messages));
        resultObj.put("deviceTag", finalDevice.getTag());
        resultObj.put("regionId", finalDevice.getRegionId());

        log.info("操作完成，返回结果: {}", resultObj);
        return new JSONArray().fluentAdd(resultObj);
    }


    private void validateInput(String deviceTag, Integer regionId, Long appId,List<String> messages) {
        if (StringUtils.isBlank(deviceTag)) {
            messages.add("设备标签 (deviceTag) 不能为空或空白");
        }
        if (regionId == null) {
            messages.add("渠道ID (regionId) 不能为空");
        }
        if(appId==null){
            messages.add("appId不能为空");
        }
    }

    private void insertDeviceAndActivation(String deviceTag, String remark, Integer regionId, List<String> messages) {
        // 此处不再处理 regionId == null 的分支，强制已在校验层拦截
        Device device = Device.builder()
                .tag(deviceTag)
                .deviceTypeId(69)
                .regionId(regionId)
                .lotCode("0202")
                .signCode("FC08204D123SWSD12")
                .activeStatus(true)
                .loginDate(LocalDateTime.now())
                .remark(remark)
                .activityTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        deviceService.save(device);
        log.info("设备入库成功，deviceTag={}", deviceTag);

        ActiveDevice activeDevice = ActiveDevice.builder()
                .deviceTag(deviceTag)
                .canUse(true)
                .remark("自动入库")
                .activeTime(LocalDateTime.now())
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();
        activeDeviceService.save(activeDevice);
        log.info("设备激活记录插入成功，deviceTag={}", deviceTag);
        messages.add("设备不存在，已成功入库并激活");
    }

    private void updateDeviceAndActivation(String deviceTag, String remark, Integer regionId, Device device, List<String> messages) {

        LambdaUpdateWrapper<Device> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(Device::getTag, deviceTag)
                .set(Device::getRegionId, regionId)
                .set(Device::getRemark, remark)
                .set(Device::getUpdateTime, LocalDateTime.now());
        deviceService.update(updateWrapper);
        log.info("设备信息更新成功，deviceTag={}", deviceTag);

        handleActiveDeviceUpdate(deviceTag, messages);
    }


    private void handleActiveDeviceUpdate(String deviceTag, List<String> messages) {
        LambdaQueryWrapper<ActiveDevice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ActiveDevice::getDeviceTag, deviceTag);
        // 获取 ActiveDevice 记录
        ActiveDevice activeDevice = activeDeviceService.getOne(queryWrapper);

        if (activeDevice != null) {
            // 使用 LambdaUpdateWrapper 构建更新条件和更新字段
            LambdaUpdateWrapper<ActiveDevice> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(ActiveDevice::getDeviceTag, deviceTag)
                    .set(ActiveDevice::getCanUse, true)
                    .set(ActiveDevice::getUpdateTime, LocalDateTime.now());
            activeDeviceService.update(updateWrapper);
            log.info("设备激活信息已更新，deviceTag={}", deviceTag);
            messages.add("设备已存在，已更新渠道和激活信息");
        } else {
            // 使用 build 方式创建 ActiveDevice 对象
            ActiveDevice insertActiveDevice = ActiveDevice.builder()
                    .deviceTag(deviceTag)
                    .canUse(true)
                    .remark("渠道更新自动补录")
                    .activeTime(LocalDateTime.now())
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();
            activeDeviceService.save(insertActiveDevice);
            log.info("设备激活信息缺失，已补录，deviceTag={}", deviceTag);
            messages.add("设备已存在，激活信息缺失，已补录");
        }
    }
    private Long handleAppAndUserInfo(Long appId, String deviceTag, List<String> messages) {
        Long userId = null;
        // 查询应用信息
        CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.loadAppInfoById(appId);
        if (Objects.nonNull(cloudAppInfoPO)) {
            log.info("已查询到应用信息，appId={}, appName={}", appId, cloudAppInfoPO.getAppName());
            // 查询用户信息
            CloudUserPO userPO = getUserByTagAndAppId(deviceTag, appId);
            if (userPO != null) {
                userId = userPO.getId();
                log.info("查询到用户信息，userId={}", userId);
            } else {
                log.warn("未查询到用户信息，deviceTag={} 和 appId={}", deviceTag, appId);
            }
        } else {
            log.warn("未找到对应的应用信息，appId={}", appId);
        }

        if (userId != null) {
            log.info("最终查询到的 userId={}", userId);
        } else {
            log.info("未能查询到有效的 userId");
        }
        return userId;
    }

    private void clearRedisCache(Long appId, Long userId, List<String> messages) {
        // 将 appId 和 userId 转为字符串，null 时打印 "null"
        String appIdStr = (appId == null) ? "null" : appId.toString();
        String userIdStr = (userId == null) ? "null" : userId.toString();

        // 如果有任意一个为 null，则记录具体值并返回
        if (appId == null || userId == null) {
            log.warn("Redis 缓存未清除，appId={}, userId={}", appIdStr, userIdStr);
            messages.add("Redis 缓存未清除，appId=" + appIdStr + "，userId=" + userIdStr);
            return;
        }

        String prefix = "cloud:app:auth:";
        String[] keysToDelete = new String[] {
                prefix + "token:" + appId + ":" + userId,
                prefix + "refresh_token:" + appId + ":" + userId,
                prefix + "token_info:" + appId + ":" + userId
        };

        for (String key : keysToDelete) {
            Boolean exists = redisTemplate.hasKey(key);
            if (Boolean.TRUE.equals(exists) && redisTemplate.delete(key)) {
                log.info("Redis 缓存清除成功，key={}", key);
                messages.add("成功清除 Redis 缓存中的 " + key);
            } else {
                log.warn("Redis 缓存未找到或删除失败，key={}", key);
                messages.add("未能清除 Redis 缓存中的 " + key);
            }
        }
    }

    /**
     * 通过设备标签（tag）和应用ID（appId）查询用户信息，不进行注册。
     *
     * @param tag   设备标签，用于唯一标识设备
     * @param appId 应用ID，标识所属的应用
     * @return 返回对应的用户信息（CloudUserPO），如果没有找到用户则返回 null
     */
    private CloudUserPO getUserByTagAndAppId(String tag, Long appId) {
        // 检查输入的 tag 和 appId 是否有效
        // 如果 tag 为空或空白，或者 appId 为 null，则直接返回 null
        if (StringUtils.isBlank(tag) || appId == null) {
            log.warn("无效的参数：tag={} 或 appId={} 为空，无法查询用户信息", tag, appId);
            return null;
        }
        // 调用外部服务（cloudUserDubboService）根据设备标签（tag）和应用ID（appId）查询用户信息
        CloudUserPO user = cloudUserDubboService.loadUserByUsername(tag, appId);
        // 如果没有找到对应的用户，返回 null
        if (user == null) {
            log.info("未查询到用户信息，tag={} 和 appId={} 对应的用户不存在", tag, appId);
        }
        return user;
    }

    /**
     * 将 List<SimpleAppInfoDTO> 转为 FastJSON 的 JSONArray 并返回
     */
    @Override
    public JSONArray getCloudAppInfo() {
        // 1. 先查询出 List<SimpleAppInfoDTO>
        List<SimpleAppInfoDTO> list = cloudAppInfoMapper.selectSimpleAppInfos();
        // 2. 转成 JSON 字符串，再解析为 JSONArray
        return JSON.parseArray(JSON.toJSONString(list));
    }

    @Override
    public void resetOfflineCert(String tag) {
        cloudOfflineCertActiveService.remove(Wrappers.<CloudOfflineCertActive>lambdaQuery()
                .eq(CloudOfflineCertActive::getTag, tag));
    }

    private Map<String, TransLangSupportVO> getTT(List<? extends Serializable> list, TranslatorNameEnum translator) {
        List<JSONObject> collect = list.parallelStream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
        //TT语言支持缓存
        Map<String, TransLangSupportVO> langIdToTtMap = collect.parallelStream()
                .filter(item -> StringUtils.isNotBlank(item.getString("tt")))
                .map(item -> TransLangSupportVO.builderTt(item.getInteger("langId"),
                        item.getString("langNameZh"),
                        item.getString("langNameEn"),
                        item.getString("tt"),
                        item.getBoolean("ttEnabled")))
                .collect(Collectors.toMap(item -> item.getLangId().toString(), mapper -> mapper));
        return langIdToTtMap;
    }

}
