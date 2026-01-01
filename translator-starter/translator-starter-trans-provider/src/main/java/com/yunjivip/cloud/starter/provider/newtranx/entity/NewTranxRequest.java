package com.yunjivip.cloud.starter.provider.newtranx.entity;

public class NewTranxRequest {
    /**
     * 合成类型 例如MP3
     */
    private String encoding;
    /**
     * 合成频率 16000
     */
    private String sample_rate;
    /**
     * 合成语种 zh-CN
     */
    private String language;

    public String getEncoding() {
        return encoding;
    }

    public void setEncoding(String encoding) {
        this.encoding = encoding;
    }

    public String getSample_rate() {
        return sample_rate;
    }

    public void setSample_rate(String sample_rate) {
        this.sample_rate = sample_rate;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
}
