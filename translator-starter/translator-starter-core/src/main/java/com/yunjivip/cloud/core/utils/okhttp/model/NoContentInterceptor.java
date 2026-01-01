package com.yunjivip.cloud.core.utils.okhttp.model;

import okhttp3.Interceptor;
import okhttp3.Protocol;
import okhttp3.Response;

import java.io.IOException;
import java.net.ProtocolException;

/**
 * @author cheng
 */
public class NoContentInterceptor implements Interceptor {
    @Override
    public Response intercept(Chain chain) throws IOException {
        Response response;
        try {
            response = chain.proceed(chain.request());
        } catch (ProtocolException e) {
            response = new Response.Builder()
                    .request(chain.request())
                    .code(204)
                    .protocol(Protocol.HTTP_1_1)
                    .build();
        }
        return response;
    }
}
