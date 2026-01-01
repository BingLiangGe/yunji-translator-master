package com.yunjivip.cloud.core.utils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.MD5;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.beanutils.BeanUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.InputStream;
import java.util.*;

/**
 * @Author wxj
 * @Date 2022/4/15
 * @Describe
 */
@Slf4j
public class FileMd5 {

    public static String convertAppFile(Object bean, String appSecret) {
        return convert(bean, appSecret, null);
    }


    public static String convertFile(Object bean, String appSecret, InputStream inputStream) {
        return convert(bean, appSecret, inputStream);

    }

    public static String convert(Object bean, String appSecret, InputStream inputStream) {
        try {
            Map<String, String> params = new HashMap<>();
            if (bean instanceof Map) {
                Map<String, Object> stringObjectMap = BeanUtil.beanToMap(bean);
                Map<String, String> finalParams = params;
                stringObjectMap.forEach((k, v) -> finalParams.put(k, String.valueOf(v)));
            } else {
                params = BeanUtils.describe(bean);
            }
            params.remove("sign");
            List<String> keys = new ArrayList<>(params.keySet());
            Collections.sort(keys);
            StringBuilder builder = new StringBuilder();
            for (String paramKey : keys) {
                if (StringUtils.isEmpty(params.get(paramKey))) {
                    continue;
                }
                builder.append(paramKey).append("=").append(params.get(paramKey));
                builder.append("&");
            }
            if (inputStream != null) {
                String fileMD5 = MD5.create().digestHex(inputStream).toLowerCase();
                builder.append(fileMD5).append("&");
            }

            if (StringUtils.isNotEmpty(appSecret)) {
                builder.append(appSecret);
            }

            log.info("params info = {}", builder);
            String sign = MD5.create().digestHex(builder.toString()).toLowerCase();

            log.info("sign = {}", sign);
            return sign;
        } catch (Exception e) {
            log.info("加密异常", e);
        }
        return "";

    }



}
