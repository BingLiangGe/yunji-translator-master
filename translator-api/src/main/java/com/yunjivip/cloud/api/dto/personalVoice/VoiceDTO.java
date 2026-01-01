package com.yunjivip.cloud.api.dto.personalVoice;

import com.yunjivip.cloud.core.validator.Groups;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.URL;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 语音 DTO
 * <p>
 * Created by mike on 2025/05/22
 */
@Getter
@Setter
public class VoiceDTO {
    // 设备号
    private String deviceTag;
    // 语音ID
    @NotBlank(groups = Groups.Update.class)
    private String voiceId;
    // 语言ID
    @NotNull(groups = Groups.Create.class)
    private Integer langId;
    // 声音名字
    @NotBlank(groups = {Groups.Create.class, Groups.Update.class})
    @Length(min = 1, max = 40, groups = {Groups.Create.class, Groups.Update.class})
    private String voiceName;
    // 声音文件地址
    @URL(groups = Groups.Create.class)
    @NotBlank(groups = Groups.Create.class)
    private String voiceUrl;

    // 查询语言ID合集
    private String[] voiceIds;

    public PersonalVoicePO toPersonalVoicePO() {
        PersonalVoicePO voicePO = new PersonalVoicePO();
        voicePO.setDeviceTag(deviceTag);
        voicePO.setLangId(langId);
        voicePO.setVoiceId(voiceId);
        voicePO.setVoiceName(voiceName);
        voicePO.setVoiceUrl(voiceUrl);
        return voicePO;
    }
}
