package com.yunjivip.cloud.core.enums;

import com.yunjivip.cloud.core.exceptions.UnsupportedMediaTypeException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @Title: TTS返回的音频流格式枚举
 * @Author: X-TAN
 * @Date: 2020/5/19 19:44
 */
@Getter
@AllArgsConstructor
public enum AudioFormatEnum {


    /**
     * wav文件格式，文件后缀.wav
     */
    WAV("wav"),

    /**
     * pcm文件格式，文件后缀.pcm
     */
    PCM("pcm"),

    /**
     * mp3文件格式，文件后缀.mp3
     */
    MP3("mp3"),

    /**
     * opus_ogg文件格式，文件后缀.ogg
     */
    OPUS_OGG("ogg"),

    /**
     * opus文件格式，文件后缀.opus
     */
    OPUS("opus");

    private final String suffix;

    public static AudioFormatEnum getEnum(String value) {
        for (AudioFormatEnum item : AudioFormatEnum.values()) {
            if (item.name().equalsIgnoreCase(value)) {
                return item;
            }
        }
        throw new UnsupportedMediaTypeException(String.format("传入的%s音频格式不支持！", value));
    }

    public String getValue(){
        return this.suffix;
    }
}
