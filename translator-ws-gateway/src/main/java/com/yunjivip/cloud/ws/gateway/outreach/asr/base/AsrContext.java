package com.yunjivip.cloud.ws.gateway.outreach.asr.base;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.microsoft.cognitiveservices.speech.SpeechRecognizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * ASR容器
 *
 * @author: X-TAN
 * @date: 2021-06-25 18:12
 */
@Slf4j
@Component
public class AsrContext {

    /**
     * 音频流缓冲区
     */
    private final LoadingCache<String, List<byte[]>> bytesCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(3, TimeUnit.SECONDS)
            .build(new CacheLoader<String, List<byte[]>>() {
                @Override
                public List<byte[]> load(String key) {
                    return null;
                }
            });

    /**
     * 初始化缓冲音频流容器
     *
     * @param sid 请求唯一标识
     */
    public void init(String sid) {
        bytesCache.put(sid, new LinkedList<>());
    }

    /**
     * 缓冲音频流
     *
     * @param sid   请求唯一标识
     * @param bytes 音频流
     */
    public void add(String sid, byte[] bytes) {
        List<byte[]> list = bytesCache.getIfPresent(sid);
        if(null == list){
            this.init(sid);
        }
        list = bytesCache.getIfPresent(sid);
        if(null != list){
            list.add(bytes);
        }
    }

    /**
     * 获取完整的音频流文件
     *
     * @param sid 请求唯一标识
     */
    public byte[] getAudio(String sid) {
        try {
            ByteArrayOutputStream stream = new ByteArrayOutputStream();
            List<byte[]> list = bytesCache.getIfPresent(sid);
            if (null == list) {
                return null;
            }
            for (byte[] it : list) {
                stream.write(it);
            }
            return stream.toByteArray();
        } catch (IOException e) {
            log.error("获取音频文件出现异常,sid：{}", sid, e);
        }
        return null;
    }

    public void invalidate(String sid){
        bytesCache.invalidate(sid);
    }

}
