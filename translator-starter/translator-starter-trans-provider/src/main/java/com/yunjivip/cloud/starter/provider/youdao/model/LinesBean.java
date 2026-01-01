package com.yunjivip.cloud.starter.provider.youdao.model;

import lombok.Data;

import java.util.List;

/**
 * 有道ocr行数据实体
 */
@Data
public class LinesBean {
    /**
     * boundingBox : 1,0,24,0,24,22,1,22
     * text_height : 26
     * words : [{"boundingBox":"1,0,24,0,24,22,1,22","word":"/**"}]
     * text : /**
     * lang : zh
     */

    private String boundingBox;
    private int text_height;
    private String text;
    //    private String lang;
    private List<WordsBean> words;
}