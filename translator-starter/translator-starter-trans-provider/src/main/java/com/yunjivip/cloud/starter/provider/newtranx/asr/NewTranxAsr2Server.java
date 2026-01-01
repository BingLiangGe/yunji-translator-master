package com.yunjivip.cloud.starter.provider.newtranx.asr;

import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.*;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.CipherUtil;
import com.yunjivip.cloud.core.utils.MD5Utils;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.callback.NewTransAsrCallback;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.java_websocket.WebSocket;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import org.springframework.stereotype.Component;

import java.io.File;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/7/13
 */
@Slf4j
@Component
public class NewTranxAsr2Server implements RemovalListener<String, WebSocketClient> {

    private static final String URL = "ws://asr.newtranx.com/v2/recognize?%s";
    private static final String PARAMS = "from=%s&ts=%s&sign=%s&apikey=%s&type=%s";
    private static final String API_KEY = "G7l7SIev";
    private static final String SECRET_KEY = "e85f4169805431d5bdd125f8e945062b59d9e069";

    private LoadingCache<String, WebSocketClient> clientCache = CacheBuilder.newBuilder()
            //30秒未使用就视为过期
            .expireAfterAccess(20, TimeUnit.SECONDS)
            .concurrencyLevel(5)
            .maximumSize(Integer.MAX_VALUE)
            .removalListener(this::onRemoval)
            .build(new CacheLoader<String, WebSocketClient>() {
                @Override
                public WebSocketClient load(String key) {
                    return null;
                }
            });

    //缓存新译自动结束的内容，用于在音频全部上送完毕之后并且识别结束之后响应
    private Map<String, String> resultFinish = new ConcurrentHashMap<>();
    //用于缓存音频是否上送完毕的标识
    private Map<String, Boolean> cacheFlag = new ConcurrentHashMap<>();

    @SneakyThrows
    public void start(WsApiCodeEnum action, String sid, String languageCode, NewTransAsrCallback callback) {
        WebSocketClient client = getClient(action, sid, languageCode, callback);
        if (!client.isOpen()) {
            client.connect();
        }
        while (!client.getReadyState().equals(WebSocket.READYSTATE.OPEN)) {
            log.info("新译 -> ASR -> 建立连接中");
            Thread.sleep(50);
        }
        clientCache.put(sid, client);
        cacheFlag.put(sid, false);
    }

    @SneakyThrows
    public void voiceToText(String sid, byte[] audioBytes) {
//        log.info("新译 -> ASR -> Doing -> sid：{}, languageCod：{}", sid, languageCode);
        WebSocketClient client = clientCache.get(sid);
        if (client == null) {
            log.error("新译 -> ASR -> 缓存中未找到该连接信息, sid：{}", sid);
            return;
        }
        client.send(audioBytes);
    }

    @SneakyThrows
    public String buildUrl(String from) {
        long ts = System.currentTimeMillis();
        String baseString = API_KEY + ts;
        //log.info("baseString:{}", baseString);
        String md5 = MD5Utils.MD5Encode(baseString);
        //log.info("md5：{}", md5);
        String sign = CipherUtil.hmacSha1Encrypt(md5, SECRET_KEY);
        //log.info("sign：{}", sign);
        String url = String.format(NewTranxAsr2Server.URL, URLEncoder.encode(String.format(PARAMS, from, ts, sign, API_KEY, "ogg_opus"), "utf8"));
        //log.info("请求URL：{}", url);
        return url;
    }

    public WebSocketClient getClient(WsApiCodeEnum action, String sid, String languageCode, NewTransAsrCallback callback) {
        WebSocketClient client = null;
        try {
            Map<String, String> httpHeaders = new HashMap<>();
            String url = buildUrl(languageCode);
            client = new WebSocketClient(new URI(url), new Draft_6455(), httpHeaders, 10000) {
                @Override
                public void onOpen(ServerHandshake arg0) {
                    log.info("新译连接成功,action:{},sid:{},url:{}", action, sid, url);
                }

                @Override
                public void onMessage(String text) {
                    log.info("新译 -> ASR -> 响应消息：{}", text);
                    JSONObject jsonObject = JSONObject.parseObject(text);
                    if (jsonObject.getInteger("code") != 200) {
                        callback.callback(action, sid, System.currentTimeMillis(), ResponseStatus.ASR_NOT_FOUND.reasonZh(), true, false);
                        return;
                    }
                    boolean isEnd = jsonObject.getBooleanValue("end");
                    boolean isFinal = jsonObject.getBooleanValue("final");
                    String resText = jsonObject.getString("text");
                    Boolean isLast = cacheFlag.get(sid);
                    if (isFinal && isEnd && isLast) {
                        //缓存失效并删除缓存的中间结果
                        clientCache.invalidate(sid);
                        resultFinish.remove(sid);
                        return;
                    }
                    //如果音频还没上送完成，新译就自动断句了。那这边需要额外处理，并缓存中间结果
                    String cache = resultFinish.get(sid);
                    if (isFinal && !isLast) {
                        //已经有缓存了
                        if (StringUtils.isNotBlank(cache)) {
                            resText = cache.concat(resText);
                        }
                        //放入缓存中
                        resultFinish.put(sid, resText);
                    }
                    //音频上送完毕，并且识别完毕
                    if (isFinal && isLast) {
                        if (StringUtils.isBlank(resText)) {
                            return;
                        }
                        if (StringUtils.isNotBlank(cache)) {
                            resText = cache.concat(resText);
                        }
                        log.info("新译 -> ASR -> 最终结果开始回调, isFinal：{}, isLast：{}, text：{}", isFinal, isLast, resText);
                    }
                    callback.callback(action, sid, System.currentTimeMillis(), resText, isFinal && isLast, true);
                }

                @Override
                public void onError(Exception arg0) {
                    arg0.printStackTrace();
                    log.error("新译 -> ASR -> 连接发生异常，已关闭连接：{}", arg0.getMessage());
                }

                @Override
                public void onClose(int arg0, String arg1, boolean arg2) {
                    log.info("{},{},{}", arg0, arg1, arg2);
                }

                @Override
                public void onMessage(ByteBuffer bytes) {
                    String response = new String(bytes.array(), StandardCharsets.UTF_8);
                    log.info("新译 -> ASR —> 响应二进制消息：{}", response);
                }
            };
        } catch (Exception e) {
            log.error("新译 -> ASR -> 识别失败 -> action：{}, sid：{}, \nerror：{}", action, sid, e);
            callback.callback(action, sid, System.currentTimeMillis(), ResponseStatus.ASR_NOT_FOUND.reasonZh(), true, false);
        }
        return client;
    }

    public void end(String sid) {
        WebSocketClient client = clientCache.getIfPresent(sid);
        if (client == null) {
            log.error("新译 -> ASR -> 缓存中找不到该客户端使用情况, sid：{}", sid);
            return;
        }
        JSONObject end = new JSONObject();
        end.put("end", true);
        client.send(end.toJSONString());
        //标识音频已经上送完毕
        cacheFlag.put(sid, true);
    }


    /*public void buildQueue(String sid, byte[] bytes) {
        Queue<byte[]> queue = cacheQueue.get(sid);
        if (queue == null) {
            queue = new LinkedBlockingQueue<>();
        }
        int filePos = 0;
        while (filePos < bytes.length) {
            int copyLength = 5120;
            byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
            filePos += copyLength;
            queue.offer(audio);
        }
        cacheQueue.put(sid, queue);
    }*/

    @Override
    public void onRemoval(RemovalNotification<String, WebSocketClient> notification) {
        log.info("新译 -> ASR -> 连接正常回收");
        WebSocketClient value = notification.getValue();
        value.close(1001, "断开连接");
    }

    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtils.readFileToByteArray(new File("/Users/mac/Downloads/test/testOgg.ogg"));
        for (int i = 0; i < 2; i++) {
            new Thread(() -> {
                try {
                    String sid = SnowFlake.nextStrId();
                    NewTranxAsr2Server server = new NewTranxAsr2Server();
                    server.start(WsApiCodeEnum.ASR, sid, "zh", new NewTransAsrCallback() {
                        @Override
                        public String callback(WsApiCodeEnum action, String sid, long time, String text, boolean isLast, boolean isSuccess) {
                            log.info("新译 -> [ASR - Callback] -> action：{}, sid：{}, time:：{}, text：{}, isLast：{}", action, sid, time, text, isLast);
                            if (isSuccess) {
                                log.info("新译 -> [ASR - Callback] -> action：{}, sid：{}, time:：{}, text：{}, isLast：{}", action, sid, time, text, isLast);
                            } else {
                                log.error("新译 -> [ASR - Callback] -> action：{}, sid：{}, time:：{}, text：{}, isLast：{}", action, sid, time, text, isLast);
                            }
                            return text;
                        }
                    });
                    int ceil = (int) Math.ceil(bytes.length / 5120);
                    int filePos = 0;
                    for (int j = 0; j < ceil && filePos < bytes.length; j++) {
                        int copyLength = 5120;
                        byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
                        filePos += copyLength;
                        server.voiceToText(sid, audio);
                        Thread.sleep(40);
                    }
                    server.end(sid);
                    Thread.sleep(100000);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        }
    }
}
