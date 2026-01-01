package com.yunjivip.cloud.dubbo.po.business;

import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.net.url.UrlPath;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import lombok.Data;

import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 个人语音
 * <p>
 * Created by mike on 2025/05/22
 */
@Data
public class PersonalVoicePO implements Serializable {
    // 主键ID
    private Long id;
    // 设备号
    private String deviceTag;
    // 是否启用
    private Boolean enabled;
    // 语音ID
    private String voiceId;
    // 语言ID
    private Integer langId;
    // 语音名
    private String voiceName;
    // 源声音文字
    private String voiceText;
    // 源声音链接地址
    private String voiceUrl;
    // 时长/秒
    private Double duration;
    // 语音合成配置json
    private JSONObject ttsConfigJson;
    // 创建时间
    private LocalDateTime createTime;
    // 更新时间
    private LocalDateTime updateTime;
    // 是否有克隆成功的提供商配置
    private Boolean hasClonedSuccess;

    /**
     * 获取提供商 tts声音克隆配置
     */
    public JSONObject getProviderTtsConfig(TranslatorNameEnum provider) {
        return getTtsConfigJson().getJSONObject(provider.name());
    }

    /**
     * 获取声音文件名
     */
    public String getVoiceFileName() {
        List<String> segments = UrlPath.of(voiceUrl, StandardCharsets.UTF_8).getSegments();
        return segments.get(segments.size() - 1);
    }

    /**
     * 获取声音文件后缀
     */
    public String getVoiceExtension() {
        return FileNameUtil.extName(getVoiceFileName());
    }
}
