package com.yunjivip.cloud.core.utils.okhttp.model;

import com.alibaba.fastjson.JSONObject;

import java.io.File;
import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

/**
 * Http请求的参数集合
 *
 * @author cheng
 */
public class HttpParam implements Serializable {

    private final static char[] MULTIPART_CHARS =
            "-_1234567890abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    private String mBoundary = null;
    private static final String NEW_LINE_STR = "\r\n";
    private static final String CONTENT_TYPE = "Content-Type: ";
    private static final String CONTENT_DISPOSITION = "Content-Disposition: ";

    public static final String CHARSET = "UTF-8";

    //文本参数和字符集
    private static final String TYPE_TEXT_CHARSET = String.format("text/plain; charset=%s",
            CHARSET);

    //字节流参数
    private static final String TYPE_OCTET_STREAM = "application/octet-stream";

    //二进制参数
    private static final byte[] BINARY_ENCODING = "Content-Transfer-Encoding: binary\r\n\r\n"
            .getBytes();
    // 文本参数
    private static final byte[] BIT_ENCODING = "Content-Transfer-Encoding: 8bit\r\n\r\n".getBytes();

    private final Map<String, Object> paramsEntries = new HashMap<>(8);
    private final ArrayList<HttpParamsEntry> mHeaders = new ArrayList<HttpParamsEntry>(4);

    private byte[] bytes = null;
    private boolean hasFile;
    private String contentType = null;

    private boolean isJson;
    private Object bodyObj = null;
    private Boolean chunked = Boolean.FALSE;

    public HttpParam() {
        this.mBoundary = generateBoundary();
    }

    public Boolean isMultiPart = Boolean.FALSE;

    public boolean isHasFile() {
        return hasFile;
    }

    public Boolean getMultiPart() {
        return isMultiPart;
    }

    public void setMultiPart() {
        isMultiPart = Boolean.TRUE;
    }

    public byte[] getBytes() {
        return null == this.bytes ? getParams().toString().getBytes() : this.bytes;
    }

    /**
     * 生成分隔符
     */
    private String generateBoundary() {
        final StringBuilder buf = new StringBuilder();
        final Random rand = new Random();
        for (int i = 0; i < 30; i++) {
            buf.append(MULTIPART_CHARS[rand.nextInt(MULTIPART_CHARS.length)]);
        }
        return buf.toString();
    }

    public void putHeaders(final String key, final String value) {
        mHeaders.add(new HttpParamsEntry(key, value));
    }

    public void put(final String key, final int value) {
        this.put(key, value + "");
    }


    /**
     * 添加文本参数
     */
    public void put(final String key, final String value) {
        paramsEntries.put(key, value);
    }


    /**
     * 添加文件参数,可以实现文件上传功能
     */
    public void put(final String key, final File file) {
        hasFile = true;
        paramsEntries.put(key, file);
    }

    public void put(final String key, final byte[] file){
        hasFile = true;
        paramsEntries.put(key, file);
    }

    public void put(byte[] bytes) {
        try {
            hasFile = true;
            this.bytes = bytes;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public StringBuilder getParams() {
        StringBuilder result = new StringBuilder();
        boolean isFirst = true;

        for (Map.Entry<String, Object> entry : paramsEntries.entrySet()) {
            if (entry.getValue() instanceof File) {
                continue;
            }
            if (entry.getValue() instanceof byte[]){
                continue;
            }
            if (!isFirst) {
                result.append("&");
            } else {
                isFirst = false;
            }
            try {
                result.append(entry.getKey()).append("=").append(URLEncoder.encode(entry.getValue().toString(), "utf8"));
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
        }

        return result;
    }

    public Map<String, Object> getParamsEntries() {
        return paramsEntries;
    }

    public ArrayList<HttpParamsEntry> getHeaders() {
        return mHeaders;
    }

    public void removeParam(String key) {
        paramsEntries.remove(key);
    }

    public void clearParams() {
        paramsEntries.clear();
    }

    public boolean isJson() {
        return isJson;
    }

    public void setJson(boolean json) {
        isJson = json;
    }

    /**
     * 直接返回请求的内容的json对象
     *
     * @return
     */
    public String getJsonBody() {
        if (isJson) {
            return null == bodyObj ? JSONObject.toJSONString(paramsEntries) : JSONObject.toJSONString(bodyObj);
        } else {
            return null;
        }
    }

    public void setJsonBody(Object obj) {
        this.bodyObj = obj;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public String getContentType() {
        return this.contentType;
    }

    public void setChunked() {
        this.chunked = Boolean.TRUE;
    }

    public boolean isChunked() {
        return chunked;
    }
}
