package com.yunjivip.cloud.api.vo;

import lombok.Data;

import java.util.List;

@Data
public class TranslationBatchVO {

    /**
     * 记录标识
     */
    private String sid;

    /**
     * 翻译后的文本内容
     */
    private List<String> texts;

    public static TranslationBatchVO builder(String sid, List<String> texts){
        TranslationBatchVO translationVO = new TranslationBatchVO();
        translationVO.setSid(sid);
        translationVO.setTexts(texts);
        return translationVO;
    }

}
