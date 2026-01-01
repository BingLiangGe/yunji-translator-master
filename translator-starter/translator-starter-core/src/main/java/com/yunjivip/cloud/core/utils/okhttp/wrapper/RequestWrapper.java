package com.yunjivip.cloud.core.utils.okhttp.wrapper;

import com.yunjivip.cloud.core.utils.okhttp.model.HttpParam;
import com.yunjivip.cloud.core.utils.okhttp.model.HttpParamsEntry;
import okhttp3.Headers;
import okhttp3.Request;

import java.util.ArrayList;


/**
 * @author cheng
 */
public interface RequestWrapper {

    /**
     * 默认的请求头构造器
     *
     * @param params
     * @return
     */
    default Headers initHeaders(HttpParam params) {
        // 创建Headers
        ArrayList<HttpParamsEntry> headers = params.getHeaders();
        Headers.Builder headerBuilder = new Headers.Builder();
        for (HttpParamsEntry entry : headers) {
            headerBuilder.add(entry.k, entry.v.toString());
        }
        return headerBuilder.build();
    }

    /**
     * 请求构造
     *
     * @return
     */
    Request create();
}