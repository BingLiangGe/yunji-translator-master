package com.yunjivip.cloud.core.utils.okhttp.utils;


import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.model.HttpParam;
import com.yunjivip.cloud.core.utils.okhttp.wrapper.*;
import okhttp3.Request;

/**
 * 请求构造的工厂
 *
 * @author cheng
 */
public class RequestFactory {

    private final HttpMethod method;
    private final HttpParam params;
    private final String url;

    /**
     * 根据这个工厂生成对应okhttp的请求
     *
     * @param method http请求方法
     * @param params http请求参数
     * @param url    http请求url
     */
    public RequestFactory(HttpMethod method, HttpParam params, String url) {
        this.method = method;
        this.params = params;
        this.url = url;
    }

    /**
     * 根据请求内容型实现请求体生成
     *
     * @return
     */
    public Request initRequest() {
        RequestWrapper wrapper;
        switch (method) {
            case GET: {
                wrapper = new GetRequestWrapper(url, params);
            }
            break;
            case WS: {
                wrapper = new WsRequestWrapper(url, params);
            }
            break;
            case PUT: {
                wrapper = new PutRequestWrapper(url, params);
            }
            break;
            case POST: {
                wrapper = new PostRequestWrapper(url, params);
            }
            break;
            default: {
//                throw new RuntimeException("暂未实现该方法");
                return null;
            }
        }
        return wrapper.create();
    }

}

