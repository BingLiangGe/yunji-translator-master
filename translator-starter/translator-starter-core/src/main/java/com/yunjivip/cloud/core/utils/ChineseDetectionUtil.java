package com.yunjivip.cloud.core.utils;

import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;

import java.util.List;

/**
 * 中文检测
 *
 * @author: X-TAN
 * @date: 2024-10-08
 */
public class ChineseDetectionUtil {

    private static final List<Long> CHINESE_LANG_IDS = Lists.newArrayList(122L, 121L, 127L);
    private static final List<Long> ENGLISH_LANG_IDS = Lists.newArrayList(26L, 14L, 15L, 16L, 17L, 18L, 19L, 20L, 21L, 22L, 23L, 24L, 25L, 26L, 396L);

    /**
     * 是否是英文id
     *
     * @param langId
     * @return
     */
    public static boolean isEnglish(long langId) {
        return ENGLISH_LANG_IDS.contains(langId);
    }

    /**
     * 是否是中文id
     *
     * @param langId
     * @return
     */
    public static boolean isChinese(long langId) {
        return CHINESE_LANG_IDS.contains(langId);
    }

    /**
     * (from = 中文 && to = 中文) || (from = 英文 && to = 英文)
     *
     * @param from
     * @param to
     * @return
     */
    public static boolean isEnglishOrChineseEqual(long from, long to) {
        return (CHINESE_LANG_IDS.contains(from) && CHINESE_LANG_IDS.contains(to)) || (ENGLISH_LANG_IDS.contains(from) && ENGLISH_LANG_IDS.contains(to));
    }

    /**
     * 中到英
     *
     * @param from
     * @param to
     * @return
     */
    public static boolean isItChineseToEnglish(long from, long to) {
        return CHINESE_LANG_IDS.contains(from) && ENGLISH_LANG_IDS.contains(to);
    }

    /**
     * 英到中
     *
     * @param from
     * @param to
     * @return
     */
    public static boolean isItEnglishToChinese(long from, long to) {
        return ENGLISH_LANG_IDS.contains(from) && CHINESE_LANG_IDS.contains(to);
    }

    /**
     * 中英互译
     *
     * @param from
     * @param to
     * @return
     */
    public static boolean isTranslationBetweenChineseAndEnglish(long from, long to) {
        boolean a = isItChineseToEnglish(from, to) || isItChineseToEnglish(to, from);
        boolean b = isItEnglishToChinese(from, to) || isItEnglishToChinese(to, from);
        return a || b;
    }

    /**
     * 检查字符串在去除标点以及特殊字符后，是否包含中文
     * -1 表示去除标点符号或特殊字符后，不含中文，但有其他的文字
     * 0 表示去除标点符号或特殊字符后，字符串为空
     * 1 表示去除标点符号或特殊字符后，字符串只包含中文
     *
     * @param text 原文本
     * @return
     */
    public static Integer isChinese(String text) {
        // 返回0：输入为空
        if (StringUtils.isBlank(text)) {
            return 0;
        }
        // 去除特殊符号和标点符号，但保留英文字符
        String cleanedText = text.replaceAll("[^\\p{IsHan}\\w]", "");
        // 返回0：去除后为空
        if (StringUtils.isBlank(cleanedText)) {
            return 0;
        }
        // 检查是否包含中文字符
        return cleanedText.chars().anyMatch(ch -> (ch >= 0x4E00 && ch <= 0x9FA5)) ? 1 : -1;
    }

    public static void main(String[] args) {
        // 应该返回 -1
        System.out.println(isChinese("Welcome to Xinjiang，how are you？"));
        // 应该返回 1
        System.out.println(isChinese("这是一个故事"));
        // 应该返回 1
        System.out.println(isChinese("Hello, 世界!"));
        // 应该返回 -1
        System.out.println(isChinese("Hello!"));
        // 应该返回 0
        System.out.println(isChinese(""));
        // 应该返回 0
        System.out.println(isChinese("!!!@#$$%"));
        // 应该返回 -1
        System.out.println(isChinese("abc def!"));
    }
}
