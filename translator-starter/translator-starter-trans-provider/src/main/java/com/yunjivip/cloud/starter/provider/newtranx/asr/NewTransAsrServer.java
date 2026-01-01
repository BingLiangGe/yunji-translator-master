package com.yunjivip.cloud.starter.provider.newtranx.asr;

import com.alibaba.fastjson.JSONObject;
import com.google.common.cache.*;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.callback.NewTransAsrCallback;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.drafts.Draft_6455;
import org.java_websocket.handshake.ServerHandshake;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/8
 */
@Slf4j
@Component
public class NewTransAsrServer implements RemovalListener<String, WebSocketClient> {

    private static final String url = "ws://221.122.93.198:8120/v2/recognize?from=";
    private static final String apiKey = "jS6BKdxI";

    private boolean isLast = false;

    //todo 多例模式下，不会造成线程安全问题。这里可以用其他容器替代
    private Map<String, String> cacheFinish = new ConcurrentHashMap<>();

    private Queue<WebSocketClient> freeClientCache=new LinkedBlockingQueue<>();

    /*private LoadingCache<String, WebSocketClient> clientCache = CacheBuilder.newBuilder()
            //30秒未使用就视为过期
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .concurrencyLevel(5)
            .maximumSize(Integer.MAX_VALUE)
            .removalListener(this::onRemoval)
            .build(new CacheLoader<String, WebSocketClient>() {
                @Override
                public WebSocketClient load(String key){
                    return null;
                }
            });*/

    public void voiceToText(WsApiCodeEnum action, String sid,String languageCode, byte[] audioBytes, NewTransAsrCallback callback) {
        Map<String, String> httpHeaders = new HashMap<>();
        httpHeaders.put("Content-Type", "audio/wav; samplerate=16000");
        httpHeaders.put("apiKey", apiKey);
        try {
            WebSocketClient client = new WebSocketClient(new URI(url + languageCode), new Draft_6455(), httpHeaders, 10000) {
                @Override
                public void onOpen(ServerHandshake arg0) {
                    log.info("连接成功，{}", arg0);
                    log.info(String.valueOf(arg0.getHttpStatus()));
                }
                @Override
                public void onMessage(String text) {
                    log.info("新译 -> ASR -> 响应消息：{}", text);
                    JSONObject jsonObject = JSONObject.parseObject(text);
                    if (jsonObject.getInteger("code") != 200) {
                        callback.callback(action, sid, System.currentTimeMillis(), ResponseStatus.ASR_NOT_FOUND.reasonZh(), true, false);
                        return;
                    }
                    boolean isFinal = jsonObject.getBooleanValue("final");
                    String resText = jsonObject.getString("text");
                    //如果音频还没上送完成，新译就自动断句了。那这边需要额外处理，并缓存中间结果
                    log.info("新译 -> ASR -> 音频上送状态：{}, 句子是否完结：{}", isLast, isFinal);
                    if (isFinal && !isLast) {
                        log.info("新译 -> ASR -> 新译主动断句, 但音频未上送完毕");
                        String cache = cacheFinish.get(sid);
                        if (StringUtils.isNotBlank(cache)) {
                            resText = cache.concat(resText);
                        }
                        cacheFinish.put(sid, resText);
                        isFinal = false;
                    }
                    //最终结果，并且音频字节也上送完毕
                    if (isFinal && isLast) {
                        log.info("新译 -> ASR -> 音频上送完毕，新译处理完成");
                        String cache = cacheFinish.get(sid);
                        resText = cache.concat(resText);
                    }
                    log.info("新译 -> ASR -> 开始回调, isLast：{}, isFinal：{}, text：{}", isLast, isFinal, resText);
                    callback.callback(action, sid, System.currentTimeMillis(), resText, isFinal, true);
                }

                @Override
                public void onError(Exception arg0) {
                    arg0.printStackTrace();
                    System.out.println("发生错误已关闭");
                }

                @Override
                public void onClose(int arg0, String arg1, boolean arg2) {
                    log.info("{},{},{}", arg0, arg1, arg2);
                    System.out.println("链接已关闭");
                }

                @Override
                public void onMessage(ByteBuffer bytes) {
                    String response = new String(bytes.array(), StandardCharsets.UTF_8);
                    log.info("新译 -> ASR —> 响应二进制消息：{}", response);
                }
            };
            client.connect();
            if (audioBytes.length > 0) {
                send(client, audioBytes);
            }
        } catch (Exception e) {
            log.error("新译 -> ASR -> 识别失败 -> action：{}, sid：{}, \nerror：{}", action, sid, e);
            callback.callback(action, sid, System.currentTimeMillis(), ResponseStatus.ASR_NOT_FOUND.reasonZh(), true, false);
        }
    }

    public void send(WebSocketClient client, byte[] bytes) throws InterruptedException {
        log.info("新译 -> ASR -> 开始上送音频 -> 音频大小：{}",bytes.length);
        int filePos = 0;
        Thread.sleep(500);
        while (filePos < bytes.length) {
            int copyLength = 720;
            byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
            filePos += copyLength;
            client.send(audio);
            Thread.sleep(20);
        }
        log.info("新译 -> ASR -> 音频上送完毕");
        isLast = true;
    }

    @Override
    public void onRemoval(RemovalNotification<String, WebSocketClient> notification) {
        log.info("新译 -> ASR -> 连接正常回收");
        WebSocketClient value = notification.getValue();
        value.close(1001,"断开连接");
    }
}
