package com.yunjivip.cloud.admin.model.business;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 *  个人语音
 * <p>
 * Created by mike on 2025/05/22
 */
@Data
@TableName("t_personal_voice")
public class PersonalVoice implements Serializable {
    // 主键ID
    @TableId(type = IdType.AUTO)
    private Long id;
    // 设备号
    private String deviceTag;
    // 是否启用
    private Boolean enabled;
    // 语言ID
    private Integer langId;
    // 语音ID
    private String voiceId;
    // 语音名
    private String voiceName;
    // 源声音文字
    private String voiceText;
    // 源声音链接地址
    private String voiceUrl;
    // 时长/秒
    private Double duration;
    // 语音合成配置json（多上游渠道配置）
    private String ttsConfig;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;

    public JSONObject getTtsConfigJson() {
        return Optional.ofNullable(ttsConfig).map(JSON::parseObject).orElseGet(JSONObject::new);
    }

    public PersonalVoicePO toPersonalVoicePO() {
        PersonalVoicePO voicePO = BeanUtil.copyProperties(this, PersonalVoicePO.class);
        voicePO.setTtsConfigJson(getTtsConfigJson());
        voicePO.setHasClonedSuccess(hashClonedSuccess());
        return voicePO;
    }

    /**
     * 是否有克隆成功的提供商配置
     */
    public boolean hashClonedSuccess() {
        JSONObject ttsConfigJson = getTtsConfigJson();
        if (MapUtil.isEmpty(ttsConfigJson)) {
            return false;
        }
        return ttsConfigJson.values().stream().map(JSONObject.class::cast)
                .anyMatch(config -> {
                    return StrUtil.equals(config.getString("status"), "SUCCESS");
                });
    }
}
