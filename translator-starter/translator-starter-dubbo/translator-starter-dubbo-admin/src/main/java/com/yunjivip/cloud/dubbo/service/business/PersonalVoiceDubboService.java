package com.yunjivip.cloud.dubbo.service.business;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;

import java.util.List;

/**
 * 个人语音 DubboService
 * <p>
 * Created by mike on 2025/05/26
 */
public interface PersonalVoiceDubboService {

    /**
     * 创建个人语音
     */
    PersonalVoicePO create(PersonalVoicePO personalVoicePO);

    /**
     * 更新个人语音
     */
    PersonalVoicePO update(PersonalVoicePO personalVoicePO);

    /**
     * 删除个人语音
     */
    boolean delete(String deviceTag, String voiceId);

    /**
     * 启用个人语音
     */
    boolean enable(String deviceTag, String voiceId, boolean enable);

    /**
     * 更新tts配置json
     */
    void updateTtsConfigJson(Long id, JSONObject ttsConfigJson);

    /**
     * 查询单个语音
     */
    PersonalVoicePO getById(String deviceTag, String voiceId);

    /**
     * 查询多个语音
     */
    List<PersonalVoicePO> getByIds(String deviceTag, String... voiceIds);

    /**
     * 查询已启用语音
     */
    PersonalVoicePO getEnabled(String deviceTag);

    /**
     * 查询语音列表
     */
    List<PersonalVoicePO> list(String deviceTag);

    /**
     * 获取未完成的任务
     */
    List<PersonalVoicePO> getNotCompletedTasks(TranslatorNameEnum translatorEnum, List<String> checkStatusList);
}
