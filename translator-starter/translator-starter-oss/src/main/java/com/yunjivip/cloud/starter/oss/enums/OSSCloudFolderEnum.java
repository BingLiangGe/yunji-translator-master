package com.yunjivip.cloud.starter.oss.enums;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.util.stream.Stream;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/1
 */
@Getter
@AllArgsConstructor
public enum OSSCloudFolderEnum {
    /**
     * 文本翻译文件夹前缀
     */
    TEXT_TRANSLATION("cloud/text-translation/trans/"),
    /**
     * 文本翻译译文文件夹
     */
    TEXT_TRANSLATION_ORIGINAL("cloud/text-translation/original/"),

    /**
     * 语音速记音频文件夹前缀
     */
    PHONETIC_SHORTHAND_VOICE("cloud/phonetic-shorthand/voice/"),

    /**
     * 语音速记文本文件夹前缀
     */
    PHONETIC_SHORTHAND_TEXT("cloud/phonetic-shorthand/text/"),

    /**
     * 录音转写音频文件夹前缀
     */
    RECORDING_TO_TEXT_VOICE("cloud/recording-to-text/voice/"),

    /**
     * 录音转写文本文件夹前缀
     */
    RECORDING_TO_TEXT_TEXT("cloud/recording-to-text/text/"),

    /**
     * 对话翻译文件夹前缀
     */
    DIALOGUE_TRANSLATE("cloud/dialogue-translate/"),

    /**
     * 拍照翻译文件夹前缀
     */
    PHOTO_TRANS("cloud/photo-trans/"),

    /**
     * 拍照翻译xml 文件夹前缀
     */
    PHOTO_TRANS_XML("cloud/photo-trans/xml/"),

    /**
     * 同声传译文件夹前缀
     */
    SIMULTANEOUS_INTERPRETING("cloud/simultaneous-interpreting/"),

    /**
     * 导出同步文件夹前缀
     */
    EXPORT_SYNC("cloud/export-sync/"),

    ;

    /**
     * 文件夹名称
     */
    private final String folder;

    public static OSSCloudFolderEnum getFolder(String name) {
        return Stream.of(OSSCloudFolderEnum.values()).filter(item -> item.name().equalsIgnoreCase(name)).findFirst().orElseThrow(() -> new BusinessException(ResponseStatus.NOT_FOUND, "未找到对应文件夹"));
    }
}
