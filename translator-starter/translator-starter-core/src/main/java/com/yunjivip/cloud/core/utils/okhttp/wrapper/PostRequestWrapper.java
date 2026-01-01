package com.yunjivip.cloud.core.utils.okhttp.wrapper;


import com.yunjivip.cloud.core.utils.okhttp.model.HttpParam;
import com.yunjivip.cloud.core.utils.okhttp.utils.MyRequestBody;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import org.apache.commons.lang3.StringUtils;

import java.io.File;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * post请求包装
 *
 * @author cheng
 */
public class PostRequestWrapper implements RequestWrapper {

    protected final String url;
    protected final HttpParam params;

    /**
     * post请求，暂不支持文件请求
     *
     * @param url
     * @param params
     */
    public PostRequestWrapper(String url, HttpParam params) {
        this.url = url;
        this.params = params;
    }

    @Override
    public Request create() {
        return new Request.Builder()
                .url(url)
                .headers(initHeaders(params))
                .post(initBody())
                .build();
    }

    protected RequestBody initBody() {
        RequestBody body = null;
        if (!params.isHasFile()) {
            if (!params.isJson()) {
                body = MyRequestBody.create(
                        StringUtils.isBlank(params.getContentType()) ? "application/x-www-form-urlencoded" : params.getContentType(),
                        params.getParams().toString());
            } else {
                body = RequestBody.create(params.getJsonBody(), MediaType.parse("application/json"));
            }
        } else {
            Set<Map.Entry<String, Object>> entries = params.getParamsEntries().entrySet();
            //有文件且参数集合为空，说明塞入了文件流
            if (entries.isEmpty()) {
                if (params.isChunked()) {
                    body = MyRequestBody.createBlock(params.getContentType(), params.getBytes());
                } else {
                    body = MyRequestBody.create(params.getContentType(), params.getBytes());
                }
            }
            if (params.getParamsEntries().size() > 1 || params.isMultiPart) {
                MultipartBody.Builder builder = new MultipartBody.Builder();
                builder.setType(Objects.requireNonNull(MediaType.parse("multipart/form-data")));
                //创建文件请求体
                for (Map.Entry<String, Object> entry : entries) {
                    if (entry.getValue() instanceof File) {
                        builder.addFormDataPart(entry.getKey(), entry.getKey(), RequestBody.create((File) entry.getValue(), MultipartBody.FORM));
                    } else if (entry.getValue() instanceof byte[]) {
                        builder.addFormDataPart(entry.getKey(), entry.getKey(), RequestBody.create((byte[]) entry.getValue(), MultipartBody.FORM));
                    } else {
                        builder.addFormDataPart(entry.getKey(), (String) entry.getValue());
                    }
                }
                body = builder.build();
            } else {
                for (Map.Entry<String, Object> entry : entries) {
                    body = MyRequestBody.create((File) entry.getValue());
                }
            }
        }
        return body;
    }

}