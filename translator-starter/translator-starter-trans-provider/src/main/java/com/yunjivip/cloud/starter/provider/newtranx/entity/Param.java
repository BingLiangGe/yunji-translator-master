package com.yunjivip.cloud.starter.provider.newtranx.entity;

public class Param {
    /**
     * 需要合成的文字
     */
    private String text;
    /**
     * 合成配置类
     */
    private NewTranxRequest config;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public NewTranxRequest getConfig() {
        return config;
    }

    public void setConfig(NewTranxRequest config) {
        this.config = config;
    }
}
