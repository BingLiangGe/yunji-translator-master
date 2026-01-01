package com.cloud.api.test.mq;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.yunjivip.cloud.api.ApiApplication;
import com.yunjivip.cloud.api.controller.OcrController;
import com.yunjivip.cloud.api.controller.TranslationController;
import com.yunjivip.cloud.api.property.NiuProperty;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtBatchResponse;
import com.yunjivip.cloud.starter.provider.youdao.YouDaoOcrUtil;
import com.yunjivip.cloud.starter.provider.youdao.model.LinesBean;
import com.yunjivip.cloud.starter.provider.youdao.model.ResultBean;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.FileNotFoundException;
import java.util.Base64;
import java.util.List;
import java.util.stream.Collectors;

/**
 * OCRceshi
 *
 * @author: X-TAN
 * @date: 2024-10-26
 */
@Slf4j
@RunWith(org.springframework.test.context.junit4.SpringRunner.class)
@SpringBootTest(classes = ApiApplication.class)
public class OcrTest {

    @Autowired
    private NiuTranslationService niuTranslationService;

    @Autowired
    private NiuProperty niuProperty;

    @Test
    public void v33() throws FileNotFoundException {
        String langCode = "";
        String url = "http://openapi.youdao.com/ocrapi";
        String appKey = "2287e609cbca8b0a";
        String appSecretkey = "ZmBPtM529Juhb9bPxkok6U82vkK5OGXH";
        String img = Base64.getEncoder().encodeToString(FileUtil.file2byte("/Users/tanx/Desktop/WechatIMG3286.jpg"));
        try {
            ResultBean resultBean = YouDaoOcrUtil.ocrAll(url, appKey, appSecretkey, img, langCode);
            System.out.println(JSONObject.toJSONString(resultBean));
            List<String> texts = resultBean.getRegions()
                    .stream()
                    .flatMap(it -> it.getLines().stream())
                    .map(LinesBean::getText)
                    .collect(Collectors.toList());
            ProviderTtBatchResponse translation = niuTranslationService.translationBatch(NiuTtRequest.builder("mn", "zh", niuProperty.getHost(), niuProperty.getApiKey()), texts);
            String collect = texts.stream().collect(Collectors.joining(" "));
            System.out.println(JSONObject.toJSONString(translation));
            ProviderTtBatchResponse translation2 = niuTranslationService.translationBatch(NiuTtRequest.builder("mn", "zh", niuProperty.getHost(), niuProperty.getApiKey()), Lists.newArrayList(collect));
            System.out.println(JSONObject.toJSONString(translation2));
        } catch (Exception e) {
            log.error("有道OCR异常:", e);
        }
    }


}
