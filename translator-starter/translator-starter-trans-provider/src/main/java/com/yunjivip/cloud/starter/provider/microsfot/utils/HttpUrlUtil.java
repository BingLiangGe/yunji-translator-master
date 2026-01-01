package com.yunjivip.cloud.starter.provider.microsfot.utils;

import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Map;

public final class HttpUrlUtil {

    public static String getUrlWithQueryString(String url, Map<String, String> params) throws UnsupportedEncodingException {
        if (StringUtils.isEmpty(url)) {
            return url;
        }
        StringBuilder builder = new StringBuilder(url);
        if (url.contains("?")) {
            builder.append("&");
        } else {
            builder.append("?");
        }
        int i = 0;
        for (String key : params.keySet()) {
            String value = params.get(key);
            if (StringUtils.isEmpty(value)) {
                continue;
            }
            if (i != 0) {
                builder.append('&');
            }
            builder.append(key);
            builder.append('=');
            builder.append(URLEncoder.encode(value, "utf-8"));
            i++;
        }
        return builder.toString();
    }
}
