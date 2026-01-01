package com.yunjivip.cloud.starter.provider.baidu.enums;

/**
 * 百度asr的文件类型说明
 *
 * @author cheng
 */
public enum AsrFileType {

    /**
     * pcm格式
     */
    PCM("pcm"),
    /**
     * wav格式
     */
    WAV("wav"),
    /**
     * amr格式
     */
    AMR("amr"),
    /**
     * m4a格式
     */
    M4A("m4a");

    private final String format;

    AsrFileType(String format) {
        this.format = format;
    }

    public String getFormat() {
        return String.format("audio/%s", format);
    }
}
