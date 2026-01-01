package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSONArray;
import com.github.houbb.opencc4j.util.ZhConverterUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * MicrosoftCompatibles 微软兼容处理
 * <p>
 * Created by mike on 2025/03/24
 */
@Slf4j
public class MicrosoftCompatibles {

    private static volatile MicrosoftServer microsoftServer;

    private static final Integer cantoneseLangId = 119; // 中文、粤语（香港繁体）
    private static final List<Integer> chineseTraditionalLangIds = Arrays.asList(
            118, // 中文、普通话（台湾繁体）
            cantoneseLangId,
            128 // 中文（繁体）
    );
    // 粤语常见词，简体
    private static final List<String> cantoneseWords = Arrays.asList(
            "啫", "咩", "唔", "仲", "佢", "咗", "係", "咁", "畀", "啩", "食", "乜", "钟意", "中意", "憎", "揾", "睇", "仔",
            "佬", "婆", "仨", "捞", "扑", "飙", "撩", "揸", "暴", "恰", "铲", "蚊", "钿"
    );
    private static final Predicate<String> cantoneseWordPredicate =
            Pattern.compile("(" + String.join("|", cantoneseWords) + ")").asPredicate();
    // 是否为中文普通话语言
    private static final Predicate<Integer> chineseMandarinLangIdPredicate = langId -> {
        return Objects.equals(langId, 118) || Objects.equals(langId, 122) || Objects.equals(langId, 128);
    };

    private static final LoadingCache<String, Boolean> reverseLangCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(3, TimeUnit.MINUTES)
            .build(new CacheLoader<String, Boolean>() {
                @Override
                public Boolean load(String key) {
                    return null;
                }
            });

    public static void setCacheIfReverseLang(String seqOrSid, Map<Integer, String> origin, Map<Integer, String> sorted) {
        if (!new ArrayList<>(origin.keySet()).equals(new ArrayList<>(sorted.keySet()))) {
            reverseLangCache.put(seqOrSid, Boolean.TRUE);
        }
    }

    public static void removeReverseLangCache(String seqOrSid) {
        reverseLangCache.invalidate(seqOrSid);
    }

    /**
     * 语言ID排序器，中文普通话排后面
     *
     * @param original 原始语言ID map
     */
    public static Map<Integer, String> sortLangMap(Map<Integer, String> original) {
        List<Map.Entry<Integer, String>> entries = new ArrayList<>(original.entrySet());
        // 语言排序：普通话放最后
        entries.sort(Comparator.comparing(entry -> chineseMandarinLangIdPredicate.test(entry.getKey())));
        Map<Integer, String> result = new LinkedHashMap<>();
        for (Map.Entry<Integer, String> e : entries) {
            result.put(e.getKey(), e.getValue());
        }
        return result;
    }

    /**
     * 获取源语言ID，兼容处理（源语言为中文普通话的，反转放到目标语言）
     *
     * @param from 源语言ID
     * @param to   目标语言ID
     * @return 兼容处理的语言ID
     */
    public static Integer getFromLangId(Integer from, Integer to) {
        Integer[] langArray = {from, to};
        Arrays.sort(langArray, (langId1, langId2) -> {
            if (chineseMandarinLangIdPredicate.test(langId1)) {
                return langId1 != null ? 1 : -1;
            } else if (chineseMandarinLangIdPredicate.test(langId2)) {
                return langId2 != null ? -1 : 1;
            }
            return 0;
        });
        return langArray[0];
    }

    /**
     * 自动检测源语言，兼容处理
     *
     * @param detectLangId 检测到的源语言ID
     * @param from         源语言ID
     * @param to           目标语言ID
     * @return 兼容处理的语言ID
     */
    public static Integer[] autoDetectSourceLanguage(String seqOrSid, String text, Integer detectLangId, Integer from, Integer to) {
        if (microsoftServer == null) {
            microsoftServer = SpringUtil.getBean(MicrosoftServer.class);
        }
        if (StrUtil.isBlank(text)) return new Integer[]{from, to};
        // 如果语言反转了，还原顺序
        if (reverseLangCache.getIfPresent(seqOrSid) == Boolean.TRUE) {
            from = from ^ to;
            to = from ^ to;
            from = from ^ to;
        }
        Integer[] normal = {from, to}, // 正常
                reverse = {to, from}, // 反转
                detected = detectLangId.equals(from) ? normal : reverse; // 基于自带语言检测
        // 兼容粤语处理
        Integer cantoneseLangId = getCantoneseLangId(from, to);
        if (cantoneseLangId != null && cantoneseWordPredicate.test(text)) {
            return cantoneseLangId.equals(to) ? reverse : normal;
        }
        // 兼容中文繁体处理
        if (chineseTraditionalLangIds.contains(from) || chineseTraditionalLangIds.contains(to)) {
            // 繁体处理
            if (!StrUtil.equals(ZhConverterUtil.toSimple(text), text)) {
                if (chineseTraditionalLangIds.contains(from) && chineseTraditionalLangIds.contains(to)) {
                    return detected;
                }
                return chineseTraditionalLangIds.contains(to) ? reverse : normal;
            }
            // 简体，并且from和to都为中文普通话语言，并且文字包含中文
            if (chineseMandarinLangIdPredicate.test(from) && chineseMandarinLangIdPredicate.test(to)
                    && ZhConverterUtil.containsChinese(text)) {
                return detected;
            }
        }
        // 其他语言检测，优先级为：from > detectLangId > to
        JSONArray jsonArray = microsoftServer.textToDetectionJson(Collections.singletonList(text), from, detectLangId, to);
        if (CollUtil.isNotEmpty(jsonArray)) {
            Integer detectedLangId = jsonArray.getJSONObject(0).getInteger("id");
            return new Integer[]{detectedLangId, Objects.equals(detectedLangId, to) ? from : to};
        }
        return detected;
    }

    /**
     * 获取包含粤语的语言ID
     */
    private static Integer getCantoneseLangId(Integer from, Integer to) {
        if (cantoneseLangId.equals(from)) return from;
        if (cantoneseLangId.equals(to)) return to;
        return null;
    }
}
