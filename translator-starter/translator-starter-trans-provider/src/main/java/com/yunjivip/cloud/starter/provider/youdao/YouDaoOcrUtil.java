package com.yunjivip.cloud.starter.provider.youdao;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.youdao.model.OcrLineVo;
import com.yunjivip.cloud.starter.provider.youdao.model.RegionsBean;
import com.yunjivip.cloud.starter.provider.youdao.model.ResultBean;
import com.yunjivip.cloud.starter.provider.youdao.model.YouDaoOcrResult;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 有道文字识别
 */
@Slf4j
public class YouDaoOcrUtil {

    /**
     * 有道ocr工具类
     *
     * @param url        地址
     * @param appKey     appId
     * @param appSecret  app秘钥
     * @param base64Data 图片base64
     * @return
     */
    @SneakyThrows
    private static String ocr(String url, String appKey, String appSecret, String base64Data, String langCode) {
        long timeInMillis = Calendar.getInstance(Locale.CHINA).getTimeInMillis();
        String salt = String.format("%s%s", UUID.randomUUID(), timeInMillis);
        String sign = getDigestSha256(String.format("%s%s%s%s%s", appKey, truncate(base64Data), salt, timeInMillis / 1000, appSecret));
        String langType=StringUtils.isBlank(langCode) ? "auto" : langCode;
        log.info("最终使用语言类型：{}",langType);
        String result = OkUtil.instance(url)
                .method(HttpMethod.POST)
                .contentType("application/x-www-form-urlencoded")
                .params("img", base64Data)
                .params("langType", langType)
                .params("detectType", "10012")
                .params("imageType", 1)
                .params("appKey", appKey)
                .params("salt", salt)
                .params("sign", sign)
                .params("docType", "json")
                .params("signType", "v3")
                .params("curtime", timeInMillis / 1000)
                .params("angle", 1)
//                .params("column", "columns")    //onecolumn：按单列识别；columns：按多列识别。默认按单列识别
//                .params("rotate", "donot_rotate") //donot_rotate：不需要得到倾斜角度，rotate：得到倾斜角度。默认不需要
                .execute();

        if (StringUtils.isNotBlank(result)) {
            return result;
        }
        throw new BusinessException(ResponseStatus.GATEWAY_TIMEOUT, "ocr识别失败");
    }

    private static String truncate(String q) {
        if (q == null) {
            return null;
        }
        int len = q.length();
        String result;
        return len <= 20 ? q : (q.substring(0, 10) + len + q.substring(len - 10, len));
    }

    /**
     * 生成加密字段
     */
    private static String getDigestSha256(String string) {
        if (string == null) {
            return null;
        }
        char[] hexDigits = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};
        byte[] btInput = string.getBytes();
        try {
            MessageDigest mdInst = MessageDigest.getInstance("SHA-256");
            mdInst.update(btInput);
            byte[] md = mdInst.digest();
            int j = md.length;
            char[] str = new char[j * 2];
            int k = 0;
            for (byte byte0 : md) {
                str[k++] = hexDigits[byte0 >>> 4 & 0xf];
                str[k++] = hexDigits[byte0 & 0xf];
            }
            return new String(str);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }

    @SneakyThrows
    public static void main(String[] args) {
        String url = "https://openapi.youdao.com/ocrapi";
//        String appKey = "6dbc3205cd00e4a9";
//        String appSecret = "0gs5W9wallrDNkMSDXN475FwvLvrjrkd";


//        String appKey = "2dd8e49576799825";
//        String appSecret = "p93Z1jhAVEAUiQ3fTob4U5RMeVt7Y6RH";
//
        String appKey = "2287e609cbca8b0a";
        String appSecret = "ZmBPtM529Juhb9bPxkok6U82vkK5OGXH";


        byte[] bytes = FileUtil.file2byte("/Users/x-tan/Desktop/test.jpeg");

        String base64Encode = Base64.getEncoder().encodeToString(bytes);

        String ocr = ocr(url, appKey, appSecret, base64Encode, null);
        log.info("输出 -> {}", ocr);

        System.out.println(base64Encode);
        log.info("输出 -> {}", JSONObject.toJSONString(ocrTexts(url, appKey, appSecret, base64Encode, null)));
        log.info("输出 -> {}", JSONObject.toJSONString(ocrLines(url, appKey, appSecret, base64Encode, null)));
    }

    /**
     * 返回带有box的文本
     *
     * @param url
     * @param appKey
     * @param appSecret
     * @param base64Data
     * @return
     */
    public static List<OcrLineVo> ocrLines(String url, String appKey, String appSecret, String base64Data, String langCode) {
        return ocrLines(url, appKey, appSecret, base64Data, true, langCode);
    }

    private static List<OcrLineVo> ocrLines(String url, String appKey, String appSecret, String base64Data, boolean hasBox, String langCode) {
        String ocr = ocr(url, appKey, appSecret, base64Data, langCode);
        YouDaoOcrResult ocrResult = JSONObject.parseObject(ocr, YouDaoOcrResult.class);

        if ("0".equals(ocrResult.getErrorCode())) {
            List<OcrLineVo> lines = new ArrayList<>();
            List<RegionsBean> regions = ocrResult.getResult().getRegions();
            for (RegionsBean region : regions) {
                lines.addAll(
                        region.getLines().stream()
                                .map(line -> {
                                    OcrLineVo ocrLineVo = JSONObject.parseObject(JSONObject.toJSONString(line), OcrLineVo.class);
                                    if (!hasBox) {
                                        ocrLineVo.setBoundingBox(null);
                                    }
                                    return ocrLineVo;
                                })
                                .collect(Collectors.toList())
                );
            }
            return lines;
        }
        return null;
    }


    public static ResultBean ocrAll(String url, String appKey, String appSecret, String base64Data, String langCode) {
        String ocr = ocr(url, appKey, appSecret, base64Data, langCode);
        YouDaoOcrResult ocrResult = JSONObject.parseObject(ocr, YouDaoOcrResult.class);
        if ("0".equals(ocrResult.getErrorCode())) {
            return ocrResult.getResult();
        }
        return null;
    }

    /**
     * 返回ocr识别的文本集合
     */
    public static List<OcrLineVo> ocrTexts(String url, String appKey, String appSecret, String base64Data, String langCode) {
        return ocrLines(url, appKey, appSecret, base64Data, false, langCode);
    }


}
