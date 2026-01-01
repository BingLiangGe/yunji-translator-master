package com.yunjivip.cloud.core.utils.okhttp.utils;


import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Created by pc on 2017/8/8.
 */
public class TextUtil {
    /**
     * Returns true if the string is null or 0-length.
     *
     * @param str the string to be examined
     * @return true if str is null or zero length
     */
    public static boolean isEmpty(CharSequence str) {
        return str == null || str.length() == 0;
    }

    public static String nullIfEmpty(String str) {
        return isEmpty(str) ? null : str;
    }

    /**
     * Returns the length that the specified CharSequence would have if
     * spaces and control characters were trimmed from the start and end,
     * as by {@link String#trim}.
     */
    public static int getTrimmedLength(CharSequence s) {
        int len = s.length();

        int start = 0;
        while (start < len && s.charAt(start) <= ' ') {
            start++;
        }

        int end = len;
        while (end > start && s.charAt(end - 1) <= ' ') {
            end--;
        }

        return end - start;
    }

    /**
     * 来源语句检查是否有包含的关键字，忽略大小写
     *
     * @param fromStr
     * @param assertLang 带检查关键字，用 | 分割
     * @return
     */
    public static boolean isMatcher(String fromStr, String assertLang) {
        //统一转为小写
        fromStr = fromStr.toLowerCase();

        StringBuilder sb = new StringBuilder("\\b(");
        sb.append(assertLang);
        sb.append(")\\b");

        Pattern pat = Pattern.compile(sb.toString(), Pattern.CASE_INSENSITIVE);
        Matcher matcher = pat.matcher(fromStr);
        return matcher.find();
    }

    public static boolean isSql(String str) {
        String sqlLang = "select|update|union|and|or|delete|insert|trancate|char|substr|ascii|declare|exec|count" +
                "|master|into|drop|execute|sitename|user|xp_cmdshell|create|table|from|grant|use|group_concat" +
                "|column_name|information_schema.columns|table_schema|where|when|thenlike|as|case" +
                "|chr|mid|truncate|#|v4ax8kvm|aggregate|analyse";
        return isMatcher(str, sqlLang);
    }
}
