package com.yunjivip.cloud.starter.provider.newtranx;

import com.alibaba.fastjson.JSON;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalCause;
import com.yunjivip.cloud.core.annotation.TakeTimeLog;
import com.yunjivip.cloud.core.model.wsgateway.NettyReceiveListener;
import com.yunjivip.cloud.starter.provider.newtranx.asr.Client;
import com.yunjivip.cloud.starter.provider.newtranx.asr.ClientMsgHandler;
import com.yunjivip.cloud.starter.provider.newtranx.base.FileWaveStream;
import com.yunjivip.cloud.starter.provider.newtranx.client.MeetingASRClient;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * @author John
 * @description TODO
 * @since 2022-06-01  15:44
 */
@Slf4j
@Component
public class AsrServer {

    private NettyReceiveListener nettyReceiveListener;

//    private final String apiKey = "a535b1485db350f49df6c20d568022a1";

    private final String apiKey = "jS6BKdxI";

    private final String asrUrl = "ws://221.122.93.198:8120/v2/recognize?from=";
//    private final String asrUrl = "ws://192.168.18.124:30689/ws?from=";
//    private String asrUrl = "wss://api.open.newtranx.com/asr-api/v3/recognize?from=";

    private final LoadingCache<String, MeetingASRClient> clientConnectPool =
            // CacheBuilder的构造函数是私有的，只能通过其静态方法newBuilder()来获得CacheBuilder的实例
            CacheBuilder.newBuilder()
                    // 设置缓存容器的初始容量为10
                    .initialCapacity(10)
                    // 设置缓存最大容量为MAX_VALUE，超过之后就会按照LRU最近虽少使用算法来移除缓存项
                    .maximumSize(Integer.MAX_VALUE)
                    // 设置并发级别为4，并发级别是指可以同时写缓存的线程数
                    .concurrencyLevel(4)
                    //设置时间对象没有被读/写访问则对象从内存中删除(在另外的线程里面不定期维护)/访问1分钟后失效
                    .expireAfterAccess(5, TimeUnit.MINUTES)
                    // 设置写缓存后2分钟
                    .expireAfterWrite(5, TimeUnit.MINUTES)
                    // 设置缓存的移除通知
                    .removalListener(notification -> {
                        String cacheKey = (String) notification.getKey();
                        RemovalCause removalCause = notification.getCause();
                        log.info("连接池缓存移除:{},移除原因:{}", cacheKey, JSON.toJSONString(removalCause));
                        MeetingASRClient client = (MeetingASRClient) notification.getValue();
                        byte[] bytes = "EOF".getBytes(StandardCharsets.UTF_8);
                        client.writeAndFlush(bytes);
                        client.close();
                    })
                    .build(new CacheLoader<String, MeetingASRClient>() {
                        @Override
                        public MeetingASRClient load(String sessionId) {
                            String sessionFrom = sessionId.split("_")[0];
                            log.info("语种，{}",sessionFrom);
                            MeetingASRClient client = new MeetingASRClient(apiKey,sessionFrom,asrUrl.concat(sessionFrom));
                            client.connect();
                            log.info("现有连接池个数：{},创建一个新连接池:{}", clientConnectPool.size(), sessionId);
                            return client;
                        }
                    });

    @TakeTimeLog("ASR新译语音输入流接口")
    public void asrDoing(@NotNull String sessionId, @NotNull String form, @NotNull byte[] bytes, NettyReceiveListener nettyReceiveListener) {
        try {
            String poolKey = this.getCacheKey(sessionId, form);
            MeetingASRClient client = clientConnectPool.get(poolKey);
            client.setNettyReceiveListener(nettyReceiveListener);
            log.info("ASR新译语音输入流接口发送字节:{},{},{}",sessionId,form,bytes.length);
            InputStream input = new ByteArrayInputStream(bytes);
            FileWaveStream.stream(client::writeAndFlush,input);
            byte[] endBytes = "EOF".getBytes(StandardCharsets.UTF_8);
            client.writeAndFlush(endBytes);
        } catch (Exception e) {
            log.error("ASR新译语音输入流接口异常", e);
        }
    }

    private static Client client;

    public void setClient(Client client) {
        this.client = client;
    }

    @TakeTimeLog("ASR新译语音输入流接口")
    public void asrDoing(String sessionId, @NotNull String form, @NotNull byte[] bytes) {
        try {
            log.info("ASR新译语音输入流接口发送字节:{},{},{}",sessionId,form,bytes.length);
            client.clients(form,bytes);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("ASR新译语音输入流接口异常", e);
        }
    }

    /**
     * @Author face
     * @Description 获取唯一key
     * @Date 2021/11/8
     **/
    private String getCacheKey(@NotNull String sessionId, @NotNull String from) {
        return from.concat("_").concat(sessionId);
    }

}
