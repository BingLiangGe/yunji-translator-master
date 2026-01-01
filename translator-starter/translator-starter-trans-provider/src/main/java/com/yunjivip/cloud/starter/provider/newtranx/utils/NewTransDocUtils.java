package com.yunjivip.cloud.starter.provider.newtranx.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.FileMd5;
import lombok.Data;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/25
 */
@Slf4j
public class NewTransDocUtils {

    private static final String DEFAULT_COMMON = "common";

    /**
     * AppKey
     */
    private static final String APP_KEY = "BhbRo7Vm";

    /**
     * App Secret
     */
    private static final String APP_SECRET = "6187b12609c0a5f2460ad45205556dbf8c3f23db";

    /**
     * 文件上传地址URL
     */
    private static final String UPLOAD_URL = "https://api.newtranx.com/newtranx-api/open/doctrans";

    /**
     * 文件翻译状态查询URL
     */
    private static final String GET_STATE_URL = "https://api.newtranx.com/newtranx-api/open/fileinfo";

    /**
     * 翻译后的文件下载URL
     */
    private static final String DOWNLOAD_URL = "https://api.newtranx.com/newtranx-api/open/filedown";

    private static final String ttBatchUrl = "https://api.newtranx.com/newtranx-api/open/textBatch/translate";

    private static final String ttUrl = "https://api.newtranx.com/newtranx-api/open/textTranslate";


    private static final OkHttpClient httpClient;

    static {
        httpClient = new OkHttpClient.Builder()
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .connectTimeout(10, TimeUnit.SECONDS)
                .build();
    }


    public static UploadResult uploadDoc(File file, String from, String to, String common) {
        common = StringUtils.isBlank(common) ? DEFAULT_COMMON : common;
        Map<String, Object> params = new HashMap<>();
        List<String> sort = new ArrayList<>();
        params.put("appkey", APP_KEY);
        params.put("curtime", System.currentTimeMillis());
        params.put("field", common);
        params.put("from", from);
        params.put("to", to);
        sort.add("appkey");
        sort.add("curtime");
        sort.add("field");
        sort.add("from");
        sort.add("to");
        String join = join(params, sort);
        try {
            InputStream is = new FileInputStream(file);
            String sign = FileMd5.convertFile(params, APP_SECRET, is);
            String url = String.format("%s?%s&%s", UPLOAD_URL, join, "sign=" + sign);
            RequestBody body = new MultipartBody.Builder().setType(MultipartBody.FORM)
                    .addFormDataPart("file", file.getPath(),
                            RequestBody.create(MediaType.parse("application/octet-stream"), file)).build();
            Request request = new Request.Builder()
                    .url(url)
                    .method("POST", body)
                    .build();
            Response response = httpClient.newCall(request).execute();
            String result = response.body().string();
            log.info("NewTranx upload doc：{}", result);
            if (StringUtils.isBlank(result)) {
                return null;
            }
            JSONObject jsonResult = JSONObject.parseObject(result);
            Integer resultCode = jsonResult.getInteger("resultCode");
            if (resultCode != null && 200 == resultCode) {
                return jsonResult.getObject("data", UploadResult.class);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    @SneakyThrows
    public static String tt(String from, String text){
        Map<String, Object> params = new HashMap<>();
        params.put("common", "common");
        params.put("direction", from);
//        params.put("glossaryLibs","");
//        params.put("memoryLibs","");
        params.put("text", text);
//        List<String> sort=params.keySet().stream().collect(Collectors.toList());
//        String join = join(params, sort);
//        join+="&"+APP_SECRET;
        String sign = FileMd5.convertAppFile(params, APP_SECRET);
        params.put("appKey", APP_KEY);
        params.put("sign", sign);
        RequestBody requestBody = RequestBody.create(JSON.toJSONString(params), MediaType.parse("application/json;charset=utf8"));
        Request request = new Request.Builder()
                .url(ttUrl)
                .method("POST", requestBody)
                .build();
        Response response = httpClient.newCall(request).execute();
        if (response != null) {
            String result = response.body().string();
            log.info("新译 -> TT -> 响应内容：{}", result);
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer resultCode = jsonObject.getInteger("resultCode");
            if (resultCode != 200) {
                return null;
            }
            JSONArray jsonArray = jsonObject.getJSONObject("data")
                    .getJSONArray("translation")
                    .getJSONObject(0)
                    .getJSONArray("translated");
            StringBuffer sb=new StringBuffer("");
            for (int i = 0; i < jsonArray.size(); i++) {
                sb.append(jsonArray.getJSONObject(i).getString("text"));
            }
            return sb.toString();
        }
        return null;
    }

    @SneakyThrows
    public static List<String> ttBatch(String from, String[] text) {
        Map<String, Object> params = new HashMap<>();
        params.put("common", "common");
        params.put("direction", from);
//        params.put("glossaryLibs","");
//        params.put("memoryLibs","");
        String join = StringUtils.join(text);
        params.put("text", join);
//        List<String> sort=params.keySet().stream().collect(Collectors.toList());
//        String join = join(params, sort);
//        join+="&"+APP_SECRET;
        String sign = FileMd5.convertAppFile(params, APP_SECRET);
        params.put("appKey", APP_KEY);
        params.put("sign", sign);
        params.put("text",text);
        RequestBody requestBody = RequestBody.create(JSON.toJSONString(params), MediaType.parse("application/json;charset=utf8"));
        Request request = new Request.Builder()
                .url(ttBatchUrl)
                .method("POST", requestBody)
                .build();
        Response response = httpClient.newCall(request).execute();
        if (response != null) {
            String result = response.body().string();
            log.info("新译 -> TT -> 响应内容：{}", result);
            JSONObject jsonObject = JSONObject.parseObject(result);
            Integer resultCode = jsonObject.getInteger("resultCode");
            if (resultCode != 200) {
                return null;
            }
            List<String> resultList=new ArrayList<>();
            JSONArray jsonArray = jsonObject.getJSONObject("data")
                    .getJSONArray("translation")
                    .getJSONObject(0)
                    .getJSONArray("translated");

            for (int i = 0; i < jsonArray.size(); i++) {
                resultList.add(jsonArray.getJSONObject(i).getString("text"));
            }
            return resultList;
        }
        return null;
    }


    @SneakyThrows
    public static TransStatus queryTransStatus(String fileId) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("appkey", APP_KEY);
        params.put("fileId", fileId);
        String sign = FileMd5.convertAppFile(params, APP_SECRET);
        params.put("sign", sign);
        RequestBody responseBody = RequestBody.create(JSONObject.toJSONString(params), MediaType.parse("application/json;charset=utf8"));
        Request request = new Request.Builder()
                .url(GET_STATE_URL)
                .method("POST", responseBody)
                .build();
        Response response = httpClient.newCall(request).execute();
        if (response != null) {
            String result = response.body().string();
            log.info("Query NewTranx translation doc status：{}", result);
            if (StringUtils.isNotBlank(result)) {
                return JSON.parseObject(result, TransStatus.class);
            }
        }
        return null;
    }


    /**
     * 下载文件
     *
     * @param fileId 文件ID
     * @param type   类型：origin 原文 target 译文
     * @return
     */
    @SneakyThrows
    public static byte[] downloadTransFile(String fileId, DownloadType type) {
        HashMap<String, Object> params = new HashMap<>();
        params.put("appkey", APP_KEY);
        params.put("fileId", fileId);
        params.put("type", type.getValue());
        String sign = FileMd5.convertAppFile(params, APP_SECRET);
        params.put("sign", sign);

        RequestBody requestBody = RequestBody.create(JSON.toJSONString(params), MediaType.parse("application/json;charset=utf8"));
        Request request = new Request.Builder()
                .url(DOWNLOAD_URL)
                .method("POST", requestBody)
                .build();
        Response response = httpClient.newCall(request).execute();
        return response.body().bytes();
    }


    /**
     * @param params 参数按照变量名的升序排列拼接然后MD5
     * @param keys
     * @return
     */
    public static String join(Map<String, Object> params, List<String> keys) {
        StringJoiner join = new StringJoiner("&");
        for (String key : keys) {
            join.add(key + "=" + params.get(key));
        }
        return join.toString();
    }

    @SneakyThrows
    public static void main(String[] args) throws IOException {
//        File file = new File("D:/PDF_output/医学脑肿瘤.pdf");
//        UploadResult uploadResult = uploadDoc(file, "en", "zh", DEFAULT_COMMON);
//        Thread.sleep(1000);
//        TransStatus transStatus = queryTransStatus(uploadResult.getFileId());
       /* byte[] bytes = downloadTransFile("573292532591624192", DownloadType.TARGET);
        Files.write(Paths.get("D:/573292532591624192.docx"), bytes);*/
        //batch tt
        String[] text = new String[]{"你好,\n你在干什么呢?", "你吃饭了吗？"};
        System.out.println(ttBatch("zh-py", text));
    }

    enum DownloadType {

        ORIGIN("origin"),
        TARGET("target");

        private String value;

        DownloadType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Data
    static class UploadResult extends BaseResult {
        /**
         * 说明
         */
        private String success;

        /**
         * 文件ID
         */
        private String fileId;

        /**
         * 文件名
         */
        private String fileName;

        /**
         * 源语言ID
         */
        private String srcLanguage;

        /**
         * 目标语言ID
         */
        private String tgtLanguage;
    }

    @Data
    static class TransStatus {
        /**
         * 文件ID
         */
        private String fileId;

        /**
         * 文件名
         */
        private String fileName;

        /**
         * 文件扩展名
         */
        private String ext;

        /**
         * 源语言
         */
        private String srcLanguage;

        /**
         * 目标语言
         */
        private String tgtLanguage;

        /**
         * 检测到的语言
         */
        private String detectLang;

        /**
         * 1上传完成 2:格式转换 3:生成xlf文件 4:统计字数 5:待翻译 6:分析xlf文件 7:翻译 8:生成译文，9：生成原译对照，10：翻译完成
         */
        private Integer type;

        /**
         * 状态 1:进行中 2:成功 3:失败
         */
        private Integer status;

        /**
         * 对应 type 的文本描述
         */
        private String typeTxt;

        /**
         * 对应 status 的文本描述
         */
        private String statusTxt;

        /**
         * 文件字数
         */
        private Integer total;

        /**
         * 进度
         */
        private Float progress;

        /**
         * 所属领域
         */
        private String field;

    }

    @Data
    static class BaseResult {

        private Integer resultCode;

        private String resultMessage;
    }
}
