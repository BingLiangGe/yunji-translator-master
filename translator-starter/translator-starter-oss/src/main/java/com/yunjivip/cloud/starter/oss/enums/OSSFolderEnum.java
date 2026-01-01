package com.yunjivip.cloud.starter.oss.enums;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.net.url.UrlBuilder;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.stream.Stream;

/**
 * OSS仓库 = yunji-speech，该类为该仓库中的文件夹名称枚举
 *
 * @author: X-TAN
 * @date: 2021-06-29 16:03
 */
@Getter
@AllArgsConstructor
public enum OSSFolderEnum {

    /**
     * 文本翻译文件夹前缀
     */
    TEXT_TRANSLATION("text-translation/"),

    /**
     * 语音速记音频文件夹前缀
     */
    PHONETIC_SHORTHAND_VOICE("phonetic-shorthand/voice/"),

    /**
     * 语音速记文本文件夹前缀
     */
    PHONETIC_SHORTHAND_TEXT("phonetic-shorthand/text/"),

    /**
     * 录音转写音频文件夹前缀
     */
    RECORDING_TO_TEXT_VOICE("recording-to-text/voice/"),

    /**
     * 录音转写文本文件夹前缀
     */
    RECORDING_TO_TEXT_TEXT("recording-to-text/text/"),

    /**
     * 声音克隆文件夹前缀
     */
    VOICE_CLONE("voice-clone/"),
    /**
     * AI总结文件夹前缀
     */
    AI_SUMMARY("ai-summary/"),


    SOUTHERN_HOSPITAL_STATIC("southern-hospital/"),

    ;

    /**
     * 文件夹名称
     */
    private final String folder;

    public static OSSFolderEnum getFolder(String name) {
        return Stream.of(OSSFolderEnum.values()).filter(item -> item.name().equalsIgnoreCase(name)).findFirst().orElseThrow(() -> new BusinessException(ResponseStatus.NOT_FOUND, "未找到对应文件夹"));
    }

    public static OSSFolderEnum getFolderFormUrl(String url) {
        List<String> segments = UrlBuilder.of(url).getPath().getSegments();
        if (CollUtil.isNotEmpty(segments)) {
            segments.remove(segments.size() - 1);
            segments.replaceAll(s -> s.replaceAll("-", "_"));
            return getFolder(String.join("_", segments));
        }
        throw new BusinessException(ResponseStatus.NOT_FOUND, "未找到对应文件夹");
    }
}
