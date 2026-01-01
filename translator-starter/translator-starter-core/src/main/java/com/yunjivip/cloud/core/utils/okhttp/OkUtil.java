package com.yunjivip.cloud.core.utils.okhttp;

import cn.hutool.core.thread.ThreadUtil;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.okhttp.model.GzipRequestInterceptor;
import com.yunjivip.cloud.core.utils.okhttp.model.HttpParam;
import com.yunjivip.cloud.core.utils.okhttp.utils.LogInterceptor;
import com.yunjivip.cloud.core.utils.okhttp.utils.RequestFactory;
import com.yunjivip.cloud.core.utils.okhttp.utils.SSLUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.TextUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * okHttp的工具类，建造者模式，枚举<br/>
 * 使用说明，目前只支持get/post/jsonPost
 * <p>
 * //普通get
 * OkUtil.instance("http://acheng1314.cn/api/v1/findPostsByKey/999GET")
 * .params("pageNum", 1)
 * .params("pageSize", "1")
 * .method(HttpMethod.GET)
 * .execute();
 * //普通post
 * OkUtil.instance("https://acheng1314.cn/api/v1/findPostsByKey/999POST")
 * .params("pageNum", 1)
 * .params("pageSize", "1")
 * .method(HttpMethod.POST)
 * .execute();
 * //json的post提交
 * OkUtil.instance("http://localhost:8181/admin/login")
 * .params("userName", "pc859107393")
 * .params("pwd", "9945685a392931fc746b0c5023427481")
 * .method(HttpMethod.POST)
 * .jsonPost()
 * .execute();
 * </p>
 */
@Slf4j
public final class OkUtil {

//    public final static String URL = "ws://aispeak.newtranx.com/ws";
//    public final static String URL = "wss://aispeak.szyunjizn.cn/ws";
    public final static String URL = "ws://test.transadmin.szyunjizn.top/ws";
    //String url = "ws://translation.yunjivip.cn/ws";
    //String url = "ws://testhktransws.yunjivip.cn/trans/ws";
    //String url = "ws://test.translation.yunjivip.cn/ws";

    //    public final static String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJ0YWciOiIwMjEyMzQwMzk4RjYiLCJmdW5jIjoiMSIsImV4cCI6MTcyMzcyMTU0OSwidXNlcklkIjoiMTgwNTA2OTYyMzMwNDQ3ODcyMiIsImFwcElkIjoiMTAwMDcifQ.-BuYTKZWPA5y41mZddpkN7A0zzWFWIgH_Rak3vHcdQ0";
    public final static String TOKEN = "eyJhbGciOiJIUzI1NiJ9.eyJ0YWciOiIwMjEyMzQwMzk4RjYiLCJmdW5jIjoiMSIsImV4cCI6MTcyMzcyMTU0OSwidXNlcklkIjoiMTgwNTA2OTYyMzMwNDQ3ODcyMiIsImFwcElkIjoiMTAwMDcifQ.-BuYTKZWPA5y41mZddpkN7A0zzWFWIgH_Rak3vHcdQ0";


    private final String url;
    private final HttpParam params = new HttpParam();

    private boolean isGzip = false;

    private HttpMethod method = HttpMethod.GET;
    private OkHttpClient client;

    private OkUtil(OkHttpClient client, String url) {
        this.client = client;
        this.url = url;
    }

    public static OkUtil instance(String url) {
        return instance(null, url);
    }

    public static OkUtil instance(OkHttpClient client, String url) {
        return new OkUtil(client, url);
    }

    public OkUtil method(HttpMethod method) {
        this.method = method;
        return this;
    }

    public OkUtil gzip(boolean isGzip) {
        this.isGzip = isGzip;
        return this;
    }

    public OkUtil contentType(String contentType) {
        params.setContentType(contentType);
        return this;
    }

    public OkUtil params(String key, String value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, List<? extends Serializable> value) {
        params.put(key, value.toString());
        return this;
    }

    public OkUtil params(String key, int value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, long value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, boolean value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, float value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, double value) {
        params.put(key, value + "");
        return this;
    }

    public OkUtil params(String key, char value) {
        params.put(key, value);
        return this;
    }

    /**
     * 开启jsonPost请求
     *
     * @return
     */
    public OkUtil jsonPost(Object obj) {
        params.setJson(Boolean.TRUE);
        params.setJsonBody(obj);
        return this;
    }

    public OkUtil isMultiPart() {
        params.setMultiPart();
        return this;
    }

    /**
     * 开启jsonPost请求
     *
     * @return
     */
    public OkUtil jsonPost() {
        return this.jsonPost(null);
    }

    /**
     * 添加map集合，推荐使用 Map<String,String>>
     *
     * @param map
     * @return
     */
    public OkUtil params(Map<String, Object> map) {
        if (!map.isEmpty()) {
            for (Map.Entry<String, Object> stringObjectEntry : map.entrySet()) {
                params.put(stringObjectEntry.getKey(), stringObjectEntry.getValue() + "");
            }
        }
        return this;
    }

    /**
     * 添加map集合，推荐使用 Map<String,String>>
     *
     * @param map
     * @return
     */
    public OkUtil paramsSort(SortedMap<String, String> map) {
        if (!map.isEmpty()) {
            for (Map.Entry<String, String> stringObjectEntry : map.entrySet()) {
                params.put(stringObjectEntry.getKey(), stringObjectEntry.getValue());
            }
        }
        return this;
    }

    public OkUtil params(String key, File value) {
        params.put(key, value);
        return this;
    }

    public OkUtil params(String key, byte[] value) {
        params.put(key, value);
        return this;
    }

    public void removeParam(String key) {
        params.removeParam(key);
    }

    public void removeAllParams() {
        params.clearParams();
    }

    /**
     * 建造者模式，添加请求头
     *
     * @param key   key
     * @param value value
     * @return
     */
    public OkUtil header(String key, String value) {
        params.putHeaders(key, value);
        return this;
    }

    /**
     * 建造者模式，添加请求头
     *
     * @param headers
     * @return
     */
    public OkUtil headers(Map<String, String> headers) {
        if (null != headers && headers.size() > 0) {
            for (Map.Entry<String, String> entry : headers.entrySet()) {
                params.putHeaders(entry.getKey(), entry.getValue());
            }
        }
        return this;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public String execute() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().string();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public Response executeResponse() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            return response;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    /**
     * 构造ws的请求
     *
     * @return
     */
    public WebSocket initWs(WebSocketListener listener) {
        if (TextUtil.isEmpty(url) || !(url.contains("ws://") || url.contains("wss://"))) {
            throw new IllegalArgumentException("Url can not be supported !");
        }
        OkHttpClient mOkHttpClient = new OkHttpClient.Builder()
                //设置读取超时时间
                .readTimeout(3, TimeUnit.SECONDS)
                //设置写的超时时间
                .writeTimeout(3, TimeUnit.SECONDS)
                //设置连接超时时间
                .connectTimeout(3, TimeUnit.SECONDS)
//                .pingInterval(40, TimeUnit.SECONDS)
                .build();

        //构造请求
        return mOkHttpClient.newWebSocket(initRequest(), listener);
    }

    public static OkHttpClient newClient() {
        return newClient(true);
    }

    public static OkHttpClient newClient(boolean logRequest) {
        return newClient(logRequest, false, 10, 10, 10);
    }

    public static OkHttpClient newClient(long connectTimeout, long readTimeout, long writeTimeout) {
        return newClient(false, false, connectTimeout, readTimeout, writeTimeout);
    }

    public static OkHttpClient newClient(boolean logRequest, boolean gzip, long connectTimeout, long readTimeout, long writeTimeout) {
        return newClient(Runtime.getRuntime().availableProcessors() * 2, 500,
                logRequest, gzip, Duration.ofMinutes(3), connectTimeout, readTimeout, writeTimeout);
    }

    public static OkHttpClient newClient(int corePoolSize, int maxPoolSize, boolean logRequest, boolean gzip,
                                         Duration keepAlive, long connectTimeout, long readTimeout, long writeTimeout) {
        // 减少重复的TLS握手开销
        System.setProperty("jdk.tls.sessionCacheSize", "1000");
        System.setProperty("jdk.tls.sessionCacheTimeout", "60000");

        ThreadPoolExecutor executor = ThreadUtil.newExecutor(corePoolSize, maxPoolSize);
        Dispatcher dispatcher = new Dispatcher(executor);
        OkHttpClient.Builder builder = new OkHttpClient.Builder()
                .dispatcher(dispatcher)
                .connectionPool(new ConnectionPool(100, keepAlive.toMillis(), TimeUnit.MILLISECONDS))
                .protocols(Arrays.asList(Protocol.HTTP_1_1, Protocol.HTTP_2))
                .sslSocketFactory(SSLUtil.createSSLSocketFactory(), new SSLUtil.TrustAllManager())
                .hostnameVerifier(new SSLUtil.TrustAllHostnameVerifier())
                .retryOnConnectionFailure(true);
        if (gzip) {
            builder.addInterceptor(new GzipRequestInterceptor());
        }
        if (logRequest) {
            builder.addInterceptor(new LogInterceptor());
        }
        if (connectTimeout >= 0) builder.connectTimeout(connectTimeout, TimeUnit.SECONDS);
        if (readTimeout >= 0) builder.readTimeout(readTimeout, TimeUnit.SECONDS);
        if (writeTimeout >= 0) builder.writeTimeout(writeTimeout, TimeUnit.SECONDS);
        return builder.build();
    }

    /**
     * 构造带有ping-pong的ws请求
     *
     * @return
     */
    public WebSocket initPingWs(WebSocketListener listener) {
        if (TextUtil.isEmpty(url) || !(url.contains("ws://") || url.contains("wss://"))) {
            throw new IllegalArgumentException("Url can not be supported !");
        }
        OkHttpClient mOkHttpClient = new OkHttpClient.Builder()
                //设置读取超时时间
                .readTimeout(3, TimeUnit.SECONDS)
                //设置写的超时时间
                .writeTimeout(3, TimeUnit.SECONDS)
                //设置连接超时时间
                .connectTimeout(3, TimeUnit.SECONDS)
                .pingInterval(40, TimeUnit.SECONDS)
                .build();

        //构造请求
        return mOkHttpClient.newWebSocket(initRequest(), listener);
    }

    /**
     * 获取响应输入流，不关流，交给使用方自己关
     *
     * @return {@link InputStream }
     */
    public InputStream executeUnClosingStream() {
        return Optional.ofNullable(executeUnClosingSource()).map(BufferedSource::inputStream).orElse(null);
    }

    /**
     * 获取BufferedSource，不关流，交给使用方自己关
     *
     * @return {@link BufferedSource }
     */
    public BufferedSource executeUnClosingSource() {
        Response response = beforeExecute();
        if (null == response) {
            return null;
        }
        return Optional.ofNullable(response.body()).map(ResponseBody::source).orElse(null);
    }

    /**
     * 获取Response，不关流，交给使用方自己关
     *
     * @return {@link BufferedSource }
     */
    public Response executeUnClosingResponse() {
        return beforeExecute();
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public InputStream executeStream() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().byteStream();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * 同步执行，并返回请求响应内容
     *
     * @return
     */
    public byte[] executeBytes() {
        try (Response response = beforeExecute()) {
            if (null == response) {
                throw new IOException("请求失败，无响应结果！");
            }
            if (null != response.body()) {
                return response.body().bytes();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }


    private Response beforeExecute() {
        if (TextUtil.isEmpty(url)) {
            throw new IllegalArgumentException("Url can not be null!");
        }

        //构造请求
        Request request = initRequest();

        Response response;
        try {
            if (client != null) {
                response = client.newCall(request).execute();
            } else if (isGzip) {
                response = gzipHttpClient
                        .newCall(request)
                        .execute();
            } else {
                response = httpClient
                        .newCall(request)
                        .execute();
            }
            return response;
        } catch (IOException e) {
            log.error("--> 请求失败", e);
            return null;
        }
    }

    /**
     * 构造请求，根据请求类型不同，此处应该采用工厂模式
     *
     * @return
     */
    private Request initRequest() {
        return new RequestFactory(method, params, url).initRequest();
    }

    public OkUtil body(byte[] file) {
        params.put(file);
        return this;
    }

    public OkUtil body(String body) {
        return body(body.getBytes(StandardCharsets.UTF_8));
    }

    public OkUtil body(JSONObject body) {
        return body(body.toString());
    }

    @SneakyThrows
    public OkUtil transferEncoding() {
        if (HttpMethod.GET.equals(method)) {
            throw new Exception("http method can not be get!");
        }
        params.setChunked();
        params.putHeaders("Transfer-Encoding", "chunked");
        return this;
    }

    private static final OkHttpClient httpClient = newClient(true);
    private static final OkHttpClient gzipHttpClient = newClient(true, true, 10, 10, 10);
}
