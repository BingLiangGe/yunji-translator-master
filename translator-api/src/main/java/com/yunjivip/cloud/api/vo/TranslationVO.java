package com.yunjivip.cloud.api.vo;

import lombok.Data;

@Data
public class TranslationVO {

    /**
     * 记录标识
     */
    private String sid;

    /**
     * 翻译后的文本内容
     */
    private String text;

    /**
     * tts url
     */
    private String url;

    public static TranslationVO builder(String sid, String text){
        TranslationVO translationVO = new TranslationVO();
        translationVO.setSid(sid);
        translationVO.setText(text);
        return translationVO;
    }

    public static TranslationVO builder(String sid, String text, String url){
        TranslationVO translationVO = builder(sid, text);
        translationVO.setUrl(url);
        return translationVO;
    }
}
