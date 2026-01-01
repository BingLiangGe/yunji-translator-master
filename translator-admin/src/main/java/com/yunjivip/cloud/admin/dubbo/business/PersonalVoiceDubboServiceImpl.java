package com.yunjivip.cloud.admin.dubbo.business;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.admin.model.business.PersonalVoice;
import com.yunjivip.cloud.admin.service.PersonalVoiceService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;
import com.yunjivip.cloud.dubbo.service.business.PersonalVoiceDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 个人语音 DubboService实现类
 * <p>
 * Created by mike on 2025/05/26
 *
 * @see PersonalVoiceDubboService
 */
@Service
@DubboService
public class PersonalVoiceDubboServiceImpl implements PersonalVoiceDubboService {

    @Autowired
    private PersonalVoiceService personalVoiceService;

    @Override
    public PersonalVoicePO create(PersonalVoicePO personalVoicePO) {
        Integer count = personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, personalVoicePO.getDeviceTag())
                .eq(PersonalVoice::getVoiceName, personalVoicePO.getVoiceName())
                .count();
        if (count > 0) {
            throw new BusinessException(ResponseStatus.CONFLICT);
        }
        String[] uuids = UUID.randomUUID().toString().split("-");
        String voiceId = personalVoicePO.getDeviceTag() + "_" + uuids[uuids.length - 1];

        PersonalVoice personalVoice = new PersonalVoice();
        personalVoice.setDeviceTag(personalVoicePO.getDeviceTag());
        personalVoice.setVoiceId(voiceId);
        personalVoice.setLangId(personalVoicePO.getLangId());
        personalVoice.setVoiceName(personalVoicePO.getVoiceName());
        personalVoice.setVoiceText(personalVoicePO.getVoiceText());
        personalVoice.setVoiceUrl(personalVoicePO.getVoiceUrl());
        personalVoice.setDuration(personalVoicePO.getDuration());
        personalVoice.setTtsConfig(new JSONObject().toString());
        personalVoice.setCreateTime(LocalDateTime.now());
        personalVoice.setUpdateTime(LocalDateTime.now());
        personalVoiceService.save(personalVoice);
        return personalVoice.toPersonalVoicePO();
    }

    @Override
    public PersonalVoicePO update(PersonalVoicePO personalVoicePO) {
        PersonalVoice personalVoice = personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, personalVoicePO.getDeviceTag())
                .eq(PersonalVoice::getVoiceId, personalVoicePO.getVoiceId())
                .one();
        if (personalVoice == null) {
            throw new BusinessException(ResponseStatus.NOT_FOUND);
        }
        Integer count = personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, personalVoicePO.getDeviceTag())
                .eq(PersonalVoice::getVoiceName, personalVoicePO.getVoiceName())
                .count();
        if (count > 0) {
            throw new BusinessException(ResponseStatus.CONFLICT);
        }
        personalVoice.setVoiceName(personalVoicePO.getVoiceName());
        personalVoiceService.updateById(personalVoice);
        return personalVoice.toPersonalVoicePO();
    }

    @Override
    public boolean delete(String deviceTag, String voiceId) {
        return personalVoiceService.lambdaUpdate()
                .eq(PersonalVoice::getDeviceTag, deviceTag)
                .eq(PersonalVoice::getVoiceId, voiceId)
                .remove();
    }

    @Override
    public boolean enable(String deviceTag, String voiceId, boolean enable) {
        if (enable) {
            // 只启用当前，其余设置为禁用
            List<PersonalVoice> voiceList = personalVoiceService.lambdaQuery()
                    .eq(PersonalVoice::getDeviceTag, deviceTag)
                    .list();
            for (PersonalVoice personalVoice : voiceList) {
                if (StrUtil.equals(personalVoice.getVoiceId(), voiceId)) {
                    // 判断是否有克隆成功的提供商
                    if (!personalVoice.hashClonedSuccess()) {
                        throw new BusinessException(ResponseStatus.VOICE_NOT_CLONED);
                    }
                    personalVoice.setEnabled(Boolean.TRUE);
                } else {
                    if (personalVoice.getEnabled() == Boolean.TRUE) {
                        personalVoice.setEnabled(Boolean.FALSE);
                    }
                }
            }
            return personalVoiceService.updateBatchById(voiceList);
        } else {
            // 取消当前启用
           return personalVoiceService.lambdaUpdate()
                    .set(PersonalVoice::getEnabled, Boolean.FALSE)
                    .eq(PersonalVoice::getDeviceTag, deviceTag)
                    .eq(PersonalVoice::getVoiceId, voiceId)
                    .update();
        }
    }

    @Override
    public void updateTtsConfigJson(Long id, JSONObject ttsConfigJson) {
        personalVoiceService.lambdaUpdate()
                .set(PersonalVoice::getTtsConfig, ttsConfigJson.toJSONString())
                .eq(PersonalVoice::getId, id)
                .update();
    }

    @Override
    public PersonalVoicePO getById(String deviceTag, String voiceId) {
        PersonalVoice personalVoice = personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, deviceTag)
                .eq(PersonalVoice::getVoiceId, voiceId).one();
        if (personalVoice == null) {
            throw new BusinessException(ResponseStatus.NOT_FOUND);
        }
        return personalVoice.toPersonalVoicePO();
    }

    @Override
    public List<PersonalVoicePO> getByIds(String deviceTag, String... voiceIds) {
        return personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, deviceTag)
                .in(PersonalVoice::getVoiceId, Arrays.asList(voiceIds))
                .orderByAsc(PersonalVoice::getId)
                .list().stream()
                .map(PersonalVoice::toPersonalVoicePO)
                .collect(Collectors.toList());
    }

    @Override
    public PersonalVoicePO getEnabled(String deviceTag) {
        PersonalVoice personalVoice = personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, deviceTag)
                .eq(PersonalVoice::getEnabled, Boolean.TRUE)
                .one();
        // 可用，并且已克隆成功
        if (personalVoice != null && personalVoice.hashClonedSuccess()) {
            return personalVoice.toPersonalVoicePO();
        }
        return null;
    }

    @Override
    public List<PersonalVoicePO> list(String deviceTag) {
        return personalVoiceService.lambdaQuery()
                .eq(PersonalVoice::getDeviceTag, deviceTag)
                .orderByDesc(PersonalVoice::getCreateTime)
                .list()
                .stream().map(PersonalVoice::toPersonalVoicePO)
                .collect(Collectors.toList());
    }

    @Override
    public List<PersonalVoicePO> getNotCompletedTasks(TranslatorNameEnum translatorEnum, List<String> checkStatusList) {
        if (checkStatusList == null || CollUtil.isEmpty(checkStatusList)) {
            return Collections.emptyList();
        }
        String inStatusList = CollUtil.join(checkStatusList, ",", "'", "'");
        return personalVoiceService.lambdaQuery()
                .apply(String.format("%s_status IN (%s)", translatorEnum.name().toLowerCase(), inStatusList))
                .orderByAsc(PersonalVoice::getCreateTime)
                .list()
                .stream().map(PersonalVoice::toPersonalVoicePO)
                .collect(Collectors.toList());
    }
}
