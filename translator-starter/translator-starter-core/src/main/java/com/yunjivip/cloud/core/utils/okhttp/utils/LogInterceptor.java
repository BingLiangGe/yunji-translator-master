package com.yunjivip.cloud.core.utils.okhttp.utils;

import lombok.extern.slf4j.Slf4j;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okio.Buffer;

import java.io.IOException;
import java.nio.charset.Charset;

import static com.alibaba.fastjson.util.IOUtils.UTF8;

/**
 * 日志拦截
 *
 * @author cheng
 */
@Slf4j
public class LogInterceptor implements Interceptor {

    @Override
    public okhttp3.Response intercept(Chain chain) throws IOException {
        StringBuilder builder = new StringBuilder();
        //builder.append("|=============开始===============|\n");
        Request request = chain.request();
        long startTime = System.currentTimeMillis();
        okhttp3.Response response = chain.proceed(chain.request());
        //builder.append(String.format("請求完成--->over time:%s毫秒\n", System.currentTimeMillis() - startTime));
        builder.append(String.format("請求地址--->url:%s\n", request.url()));
        okhttp3.MediaType mediaType = response.body().contentType();
        byte[] content = response.body().bytes();

        try {
            RequestBody requestBody = request.body();
            MediaType contentType = null;
            if (requestBody != null) {
                contentType = requestBody.contentType();
            }

            if (null != contentType && TextUtil.isMatcher(contentType.toString(), "text|html|xml|json")) {
                //builder.append(String.format("request--->content:%s\n", request.toString()));
            }
            //builder.append(String.format("request--->headers:%s\n", request.headers().toString()));
            if (null != request.body() && null != contentType) {
                //builder.append(String.format("request--->contentType:%s\n", contentType.toString()));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        String method = request.method();
        if ("POST".equals(method)) {
            if (null != request.body()) {
                RequestBody requestBody = request.body();
                MediaType contentType = requestBody.contentType();
                if (null != contentType && TextUtil.isMatcher(contentType.toString(), "text|html|xml|json")) {
                    String body = null;
                    Buffer buffer = new Buffer();
                    requestBody.writeTo(buffer);
                    Charset charset = UTF8;
                    charset = contentType.charset(UTF8);
                    if (charset != null) {
                        body = buffer.readString(charset);
                        //请求内容超过1024长度的时候，忽略一部分内容
                        if (body.length() > 1024) {
                            body = body.substring(0, 1024);
                        }
                    }
                    builder.append(String.format("request--->params:%s\n", body));
                }
            }
        }
        long duration = System.currentTimeMillis() - startTime;
        if (null != mediaType && TextUtil.isMatcher(mediaType.toString(), "text|html|xml|json")) {
            builder.append(String.format("response--->content:%s\n", new String(content)));
        }
        //builder.append(String.format("response--->over time:%s毫秒\n", duration));
        //builder.append("|=============结束===============|");
        log.info(builder.toString());
        response.close();
        return response.newBuilder().body(okhttp3.ResponseBody.create(content, mediaType)).build();
    }
}
