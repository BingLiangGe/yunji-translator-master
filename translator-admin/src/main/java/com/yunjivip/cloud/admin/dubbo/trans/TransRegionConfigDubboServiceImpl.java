package com.yunjivip.cloud.admin.dubbo.trans;

import cn.hutool.core.collection.CollectionUtil;
import com.yunjivip.cloud.admin.model.trans.channel.TransRegionConfig;
import com.yunjivip.cloud.admin.service.trans.TransDeviceService;
import com.yunjivip.cloud.admin.service.trans.TransRegionConfigService;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.service.trans.TransRegionConfigDubboService;
import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransRegionConfigVO;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/9
 */
@DubboService
public class TransRegionConfigDubboServiceImpl implements TransRegionConfigDubboService {

    @Autowired
    private TransDeviceService transDeviceService;

    @Autowired
    private TransRegionConfigService transRegionConfigService;

    @Override
    public List<TransRegionConfigVO> selectConfigByTag(String tag) {
        List<TransRegionConfig> configs =transRegionConfigService.selectTransRegionConfigByTag(tag);
        if(CollectionUtils.isEmpty(configs)){
            TransDeviceVO device = transDeviceService.getDeviceInfoByTag(tag);
            if (ObjectUtils.isNotEmpty(device)) {
                configs = transRegionConfigService.selectTransRegionConfig(device.getRegionId(), device.getDeviceTypeId());
            }
        }
        if (CollectionUtils.isEmpty(configs)) {
            return null;
        }
        List<TransRegionConfigVO> configVOS = new ArrayList<>();
        configs.stream().forEach(config -> {
            TransRegionConfigVO transRegionConfigVO = TransRegionConfigVO.builder()
                    .toId(config.getToId())
                    .fromId(config.getFromId())
                    .enable(config.isEnable())
                    .regionId(config.getRegionId())
                    .deviceTypeId(config.getDeviceTypeId())
                    .transType(TranslationModeEnum.valueOf(config.getTransType()))
                    .channelCode(TranslatorNameEnum.valueOf(config.getChannelCode()))
                    .build();
            configVOS.add(transRegionConfigVO);
        });
        return configVOS;
    }

    @Override
    public TransRegionConfigVO selectConfigByLang(Integer from, Integer to, String mode) {
        TransRegionConfig transRegionConfig = transRegionConfigService.selectConfigByLang(from, to, mode);
        if (transRegionConfig == null) {
            return null;
        }
        return TransRegionConfigVO.builder()
                .channelCode(TranslatorNameEnum.valueOf(transRegionConfig.getChannelCode()))
                .regionId(transRegionConfig.getRegionId())
                .deviceTypeId(transRegionConfig.getDeviceTypeId())
                .transType(TranslationModeEnum.valueOf(transRegionConfig.getTransType()))
                .fromId(transRegionConfig.getFromId())
                .toId(transRegionConfig.getToId())
                .enable(transRegionConfig.isEnable())
                .build();
    }
}
