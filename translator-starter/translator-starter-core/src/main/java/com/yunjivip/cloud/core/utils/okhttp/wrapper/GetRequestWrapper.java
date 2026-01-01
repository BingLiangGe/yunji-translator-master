package com.yunjivip.cloud.core.utils.okhttp.wrapper;


import com.yunjivip.cloud.core.utils.okhttp.model.HttpParam;
import com.yunjivip.cloud.core.utils.okhttp.utils.TextUtil;
import okhttp3.Request;

/**
 * get请求
 *
 * @author cheng
 */
public class GetRequestWrapper implements RequestWrapper {
    private final String url;
    private final HttpParam params;

    public GetRequestWrapper(String url, HttpParam params) {
        StringBuilder urlParams = params.getParams();
        if (!TextUtil.isEmpty(url) && !TextUtil.isEmpty(urlParams.toString())) {
            if (url.contains("?")) {
                url = url + "&" + urlParams;
            } else {
                url = url + "?" + urlParams;
            }
        }

        this.url = url;
        this.params = params;
    }

    @Override
    public Request create() {
        return new Request.Builder()
                .url(url)
                .headers(initHeaders(params))
                .get()
                .build();
    }
}