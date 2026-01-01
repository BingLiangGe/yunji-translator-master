package com.yunjivip.cloud.admin.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.device.DeviceShareMapper;
import com.yunjivip.cloud.admin.model.device.DeviceShare;
import com.yunjivip.cloud.admin.model.device.DeviceShareBind;
import com.yunjivip.cloud.admin.service.DeviceShareBindService;
import com.yunjivip.cloud.admin.service.DeviceShareService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 设备共享 Service实现类
 * <p>
 * Created by mike on 2025/05/16
 *
 * @see ServiceImpl
 * @see DeviceShareService
 */
@Slf4j
@Service
public class DeviceShareServiceImpl extends ServiceImpl<DeviceShareMapper, DeviceShare> implements DeviceShareService {

    @Autowired
    private DeviceShareBindService deviceShareBindService;

    @Override
    public String getOrCreateCode(Long appId, String deviceTag) {
        DeviceShare deviceShare = lambdaQuery().select(DeviceShare::getCode)
                .eq(DeviceShare::getAppId, appId)
                .eq(DeviceShare::getDeviceTag, deviceTag).one();
        if (deviceShare != null) {
            return deviceShare.getCode();
        }
        deviceShare = new DeviceShare();
        deviceShare.setAppId(appId);
        deviceShare.setDeviceTag(deviceTag);
        boolean saved = false;
        do {
            try {
                deviceShare.setCode(getRandomCode());
                saved = this.save(deviceShare); // 如果存在code重复保存失败，重新生成继续保存，直到成功
            } catch (DuplicateKeyException ignored) {
            }
        } while (!saved);
        log.info("设备共享生成code: {}", deviceShare.getCode());
        return deviceShare.getCode();
    }

    /**
     * 随机生成6位数code，采用 4为数字+2为字母，打乱顺序生成；排除易看错字母：ilo
     */
    private String getRandomCode() {
        String[] ints = Arrays.stream(RandomUtil.randomInts(4)).mapToObj(String::valueOf).toArray(String[]::new);
        char[] randomChars = RandomUtil.randomString(StrUtil.removeAll(RandomUtil.BASE_CHAR.toUpperCase(), "ilo"), 2).toCharArray();
        String[] strs = new String[2];
        strs[0] = String.valueOf(randomChars[0]);
        strs[1] = String.valueOf(randomChars[1]);

        String[] tokens = ArrayUtil.addAll(ints, strs);
        return String.join("", ArrayUtil.shuffle(tokens)); // 打乱数组
    }

    @Override
    public void bind(String deviceTag, String code) {
        // 1、根据code查询需要绑定的设备
        DeviceShare deviceShare = lambdaQuery().eq(DeviceShare::getCode, code).one();
        if (deviceShare == null) {
            throw new BusinessException(ResponseStatus.DEVICE_SHARE_CODE_NOT_EXISTS);
        }
        if (StrUtil.equals(deviceShare.getDeviceTag(), deviceTag)) {
            throw new BusinessException(ResponseStatus.DEVICE_SHARE_BIND_NO_ALLOWED);
        }
        // 2、校验是否已存在绑定, 主机或者客机的绑定
        // where (device_tag = #deviceTag or master_device_tag = #deviceTag) and unbind_time is null
        if (deviceShareBindService.lambdaQuery().and(wrapper -> {
                    wrapper.eq(DeviceShareBind::getDeviceTag, deviceShare.getDeviceTag())
                            .or(true, w -> {
                                w.eq(DeviceShareBind::getMasterDeviceTag, deviceShare.getDeviceTag());
                            });
                })
                .isNull(DeviceShareBind::getUnbindTime)
                .count() != 0) {
            throw new BusinessException(ResponseStatus.DEVICE_SHARE_ALREADY_BOUND);
        }
        // 3、保存设备绑定详情
        DeviceShareBind shareBind = new DeviceShareBind();
        shareBind.setDeviceTag(deviceTag);
        shareBind.setMasterDeviceTag(deviceShare.getDeviceTag());
        deviceShareBindService.save(shareBind);
        // 4、更新设备共享表的绑定详情ids
        // 重组绑定详情ids
        String[] bindIds = StrUtil.splitToArray(deviceShare.getBindIds(), StrPool.COMMA);
        bindIds = ArrayUtil.append(bindIds, String.valueOf(shareBind.getId()));
        bindIds = ArrayUtil.distinct(bindIds); // 去重
        Arrays.sort(bindIds); // 排序
        deviceShare.setBindIds(String.join(StrPool.COMMA, bindIds));
        updateById(deviceShare);
    }

    // 只有主机才能解绑
    @Override
    public void unbind(String deviceTag) {
        // 1、查找绑定详情
        List<DeviceShareBind> shareBinds = deviceShareBindService.lambdaQuery()
                .eq(DeviceShareBind::getMasterDeviceTag, deviceTag)
                .isNotNull(DeviceShareBind::getBindTime)
                .isNull(DeviceShareBind::getUnbindTime)
                .list();
        if (CollUtil.isEmpty(shareBinds)) {
            throw new BusinessException(ResponseStatus.DEVICE_SHARE_NOT_BOUND);
        }
        // 2、更新解绑时间
        shareBinds.forEach(shareBind -> shareBind.setUnbindTime(LocalDateTime.now()));
        deviceShareBindService.updateBatchById(shareBinds);
        // 3、更新设备共享主表bind_ids
        DeviceShare deviceShare = lambdaQuery()
                .eq(DeviceShare::getDeviceTag, deviceTag).one();
        deviceShare.setBindIds(StrUtil.EMPTY); // 置空绑定信息
        updateById(deviceShare);
    }

    @Override
    public DeviceShareBindInfoDTO bindInfo(String deviceTag) {
        DeviceShareBindInfoDTO bindInfoDTO = new DeviceShareBindInfoDTO();
        bindInfoDTO.setDeviceTag(deviceTag);
        // 1、获取绑定主设备
        DeviceShareBind shareBind = deviceShareBindService.lambdaQuery()
                .eq(DeviceShareBind::getDeviceTag, deviceTag)
                .isNotNull(DeviceShareBind::getBindTime)
                .isNull(DeviceShareBind::getUnbindTime)
                .one();
        if (shareBind != null) {
            bindInfoDTO.setMasterDeviceTag(shareBind.getMasterDeviceTag());
        }
        // 2、获取绑定从设备集合
        List<DeviceShareBindInfoDTO> bindDevices = deviceShareBindService.lambdaQuery()
                .select(DeviceShareBind::getDeviceTag)
                .eq(DeviceShareBind::getMasterDeviceTag, deviceTag)
                .isNotNull(DeviceShareBind::getBindTime)
                .isNull(DeviceShareBind::getUnbindTime)
                .orderByAsc(DeviceShareBind::getBindTime)
                .list().stream().map(DeviceShareBind::getDeviceTag)
                .map(this::bindInfo) // 递归获取绑定信息
                .collect(Collectors.toList());
        return bindInfoDTO.setBindDevices(CollUtil.defaultIfEmpty(bindDevices, null));
    }

    @Override
    public void updateOnline(String deviceTag, boolean online) {
        deviceShareBindService.lambdaUpdate()
                .set(DeviceShareBind::getOnline, online)
                .set(DeviceShareBind::getLastActiveTime, LocalDateTime.now())
                .eq(DeviceShareBind::getDeviceTag, deviceTag)
                .isNotNull(DeviceShareBind::getBindTime)
                .isNull(DeviceShareBind::getUnbindTime)
                .update();
    }
}
