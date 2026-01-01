package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.io.Serializable;

/**
 * 查询第三方语言支持返回数据实体
 *
 * @author: X-TAN
 * @date: 2021-05-10 21:11
 */
@Data
public class TransLangSupportVO implements Serializable {

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 语言code
     */
    private String languageCode;

    /**
     * 语言名
     */
    private String languageNameZh;

    /**
     * 语言名
     */
    private String languageNameEn;

    /**
     * 方言code
     */
    private String dialectCode;

    /**
     * 音频选择(默认女声)
     */
    private String voiceName;


    /**
     * 音频选择男声
     */
    private String voiceNameMan;

    /**
     * 男女声
     */
    private Integer gender;

    /**
     * tt是否启用
     */
    private Boolean ttEnabled;

    /**
     * asr是否启用
     */
    private Boolean asrEnabled;

    /**
     * tts是否启用
     */
    private Boolean ttsEnabled;

    /**
     * tts是否启用
     */
    private Boolean rasrEnabled;

    /**
     * 构建tts
     *
     * @param langId       语言id
     * @param languageCode 语言编码
     * @param voiceName    音频
     * @param gender       发音男女声
     * @return
     */
    public static TransLangSupportVO builderTts(Integer langId, String languageNameZh, String languageNameEn, String languageCode, String voiceName,String voiceNameMan, Integer gender,boolean ttsEnabled) {
        TransLangSupportVO vo = new TransLangSupportVO();
        vo.setLanguageNameZh(languageNameZh);
        vo.setLanguageNameEn(languageNameEn);
        vo.setLanguageCode(languageCode);
        vo.setVoiceName(voiceName);
        vo.setVoiceNameMan(voiceNameMan);
        vo.setGender(gender);
        vo.setLangId(langId);
        vo.setTtsEnabled(ttsEnabled);
        return vo;
    }

    /**
     * 构建
     *
     * @param langId       语言id
     * @param languageCode 语言编码
     * @param dialectCode  方言编码
     * @return
     */
    public static TransLangSupportVO builderAsr(Integer langId, String languageNameZh, String languageNameEn, String languageCode, String dialectCode,boolean asrEnabled) {
        TransLangSupportVO vo = new TransLangSupportVO();
        vo.setLangId(langId);
        vo.setLanguageNameZh(languageNameZh);
        vo.setLanguageNameEn(languageNameEn);
        vo.setLanguageCode(languageCode);
        vo.setDialectCode(dialectCode);
        vo.setAsrEnabled(asrEnabled);
        return vo;
    }

    /**
     * 构建
     *
     * @param langId       语言id
     * @param languageCode 语言编码
     * @return
     */
    public static TransLangSupportVO builderTt(Integer langId, String languageNameZh, String languageNameEn, String languageCode, boolean ttEnabled) {
        TransLangSupportVO vo = new TransLangSupportVO();
        vo.setLangId(langId);
        vo.setLanguageNameZh(languageNameZh);
        vo.setLanguageNameEn(languageNameEn);
        vo.setLanguageCode(languageCode);
        vo.setTtEnabled(ttEnabled);
        return vo;
    }

    /**
     * 构建
     *
     * @param langId       语言id
     * @param languageCode 语言编码
     * @return
     */
    public static TransLangSupportVO builderRasr(Integer langId, String languageNameZh, String languageNameEn, String languageCode, boolean rasrEnabled) {
        TransLangSupportVO vo = new TransLangSupportVO();
        vo.setLangId(langId);
        vo.setLanguageNameZh(languageNameZh);
        vo.setLanguageNameEn(languageNameEn);
        vo.setLanguageCode(languageCode);
        vo.setRasrEnabled(rasrEnabled);
        return vo;
    }


}
