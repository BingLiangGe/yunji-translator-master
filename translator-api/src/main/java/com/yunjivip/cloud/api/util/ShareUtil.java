package com.yunjivip.cloud.api.util;

/**
 * @author John
 * @since 2021/9/28 17:23
 */
public class ShareUtil {
    /**
     *
     * @param type 1 asr  语音速记  2  asr+tt  录音转写  3 asr+tt+tts 对话翻译
     * @return
     */
    public static String getKey(Integer type){
        String random = RandomUtil.getRandom(16);
        String str = "";
        switch (type) {
            case 1:
                str = "asr" + random;
                break;
            case 2:
                str = "asr_tt" + random;
                break;
            case 3:
                str = "asr_tt_tts" + random;
                break;
            default:
                break;
        }
        return str;
    }

    public static String getType(Integer type){
        String str = "";
        switch (type) {
            case 1:
                str = "record_S";
                break;
            case 2:
                str = "shorthand_S";
                break;
            case 3:
                str = "dialogue_S";
                break;
            default:
                break;
        }
        return str;
    }
}
