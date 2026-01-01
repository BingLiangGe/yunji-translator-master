package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Data;

/**
 * 有道ocr单词实体
 */
@Data
public class WordsBean {
    /**
     * boundingBox : 1,0,24,0,24,22,1,22
     * word : /**
     */

    private String boundingBox;
    private String word;

    public String getBoundingBox() {
        return boundingBox;
    }

    public void setBoundingBox(String boundingBox) {
        this.boundingBox = boundingBox;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }
}