package com.yunjivip.cloud.starter.provider.newtranx.utils;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/29
 */
@Slf4j
public class NewTransOcrUtils {

    private static final String TOKEN="xinyikeji20220629";

    private static final String OCR_URL="https://www.mengguyu.cn/index.php?act=nengli_api&op=ocr";

    private static final OkHttpClient httpClient;

    static {
        httpClient = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(10, TimeUnit.SECONDS)
                .build();
    }

    public static String ocr(File file, String lang){
        try {
            RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("token", TOKEN)
                    .addFormDataPart("lang", lang)
                    .addFormDataPart("img", file.getPath(),
                            RequestBody.create(MediaType.parse("application/octet-stream"), file)).build();
            Request request = new Request.Builder()
                    .url(OCR_URL)
                    .method("POST", body)
                    .build();
            long start = System.currentTimeMillis();
            Response response = httpClient.newCall(request).execute();
            long end = System.currentTimeMillis();
            String result= response.body().string();
            log.info("新译OCR -> 耗时：{}/ms",(end-start));
            log.info("新译OCR -> {}",result);
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer code = jsonObject.getInteger("code");
            if(code!=0){
                log.info("新译OCR -> 识别失败");
                return null;
            }
            return jsonObject.getString("data");
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        File file=new File("D:/zy.png");
        System.out.println(ocr(file,"mw"));
    }

}
