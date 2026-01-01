package com.yunjivip.cloud.admin.enums;

import com.yunjivip.cloud.core.exceptions.BusinessException;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/18
 */
public enum CountryTypeEnum {
    //1 英语  2 中文简体  3 中文繁体  4 日文  5 俄罗斯 6 阿拉伯 7 法语 8 印度语 9 西班牙语 10 马来-印尼语
    ENGLISH(1),
    CHINESE_SAMPLE(2),
    CHINESE_TRADITIONAL(3),
    JAPAN(4),
    RUSSIAN(5),
    ARABIC(6),
    FRENCH(7),
    HINDUSTANI(8),
    SPANISH(9),
    MALAY_INDONESIAN(10)
    ;



    private int type;

    CountryTypeEnum(int type){
        this.type=type;
    }


    public static CountryTypeEnum getType(int type){
        CountryTypeEnum[] values = values();
        for (CountryTypeEnum value : values) {
            if(value.type==type){
                return value;
            }
        }
        return null;
    }

}
