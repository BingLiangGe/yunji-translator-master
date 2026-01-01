package com.yunjivip.cloud.ws.gateway.outreach.vt.base;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import com.yunjivip.cloud.core.enums.*;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftCompatibles;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftVTLDServer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftVTLDServer.SpeechConfigInfo;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVTResultDto;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * @author mac
 */
@Slf4j
@Component
@AllArgsConstructor
public class vtLdServiceCache {
    private final VTCache vtCache;
    private final MessageConsumer messageConsumer;
    private final LoadingCache<String, MicrosoftVTLDServer> vtldInstanceCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .removalListener(this::removalServerListener)
            .build(new CacheLoader<String, MicrosoftVTLDServer>() {
                @Override
                public MicrosoftVTLDServer load(@NotNull String key) {
                    return null;
                }
            });

    /**
     * @Author junk
     * @Description 微软VT服务
     * @Date 2024/2/17  16:29
     **/
    public MicrosoftVTLDServer serviceManger(String seq, ActionEnum action) {
        try {
            MicrosoftVTLDServer serverCache = vtldInstanceCache.getIfPresent(seq);
            switch (action) {
                case INIT:
                    if (serverCache == null) {
                        VTRequest vtRequest = vtCache.getRequestBySeq(seq);
                        VtChannelSelectorVO channel = vtCache.getChannelSelectVO(seq);
                        Map<Integer, String> originLangMap = new LinkedHashMap<>();
                        originLangMap.put(channel.getVtFrom().getLangId(), channel.getVtFrom().getLanguageCode());
                        originLangMap.put(channel.getVtTo().getLangId(), channel.getVtTo().getLanguageCode());
                        Map<Integer, String> langMap = MicrosoftCompatibles.sortLangMap(originLangMap);
                        // 标记是否反转了语言
                        MicrosoftCompatibles.setCacheIfReverseLang(seq, originLangMap, langMap);

                        Map<String, Integer> langCodeMap = MapUtil.inverse(langMap);
                        Integer fromLangId = MicrosoftCompatibles.getFromLangId(channel.getVtFrom().getLangId(), channel.getVtTo().getLangId());

                        SpeechConfigInfo configInfo = MicrosoftVTLDServer.initConfig(seq, langMap.get(fromLangId), langCodeMap, vtRequest.getSound());
                        serverCache = new MicrosoftVTLDServer(seq, configInfo, langCodeMap, langCodeMap, this::callback);
                        vtldInstanceCache.put(seq, serverCache);
                    } else {
                        log.warn("微软VT-初始化存在异常，已存在实例。seq: {}", seq);
                    }
                    return serverCache;
                case CLOST:
                    Optional.ofNullable(serverCache).ifPresent(it -> it.close(seq));
                    break;
                default:
                    return serverCache;
            }
        } catch (Exception e) {
            log.error("微软VT-缓存实例异常,seq:{}", seq, e);
        }
        return null;
    }

    public void callback(String seq, MicrosoftVTResultDto dto, boolean isLast, Boolean isDisconnect) {
        if (log.isInfoEnabled()) {
            log.info("微软VT-回调,seq:{},isLast:{},isDisconnect:{},from:{},to:{},text:{},tranlText:{}", seq, isLast, isDisconnect,
                    dto.getSourceLangId(), dto.getTranslationLangId(), dto.getText(), dto.getTranlText());
        }
        VTRequest vtRequest = vtCache.getRequestBySeq(seq);
        FlagEnum flag = FlagEnum.getFlag(vtRequest.getFlag());
        if (Boolean.TRUE.equals(isDisconnect)) {
            MessageInfo fail = MessageInfo.fail(dto.getSid(), WsApiCodeEnum.VT, TranslationModeEnum.VT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.DISCONNECT);
            fail.setSeq(seq);
            messageConsumer.consumer(fail);
        } else {
            if (ObjectUtils.isEmpty(dto)) {
                MessageInfo fail = MessageInfo.fail(dto.getSid(), WsApiCodeEnum.VT, TranslationModeEnum.VT, TranslatorNameEnum.MICROSOFT.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh());
                fail.setSeq(seq);
                messageConsumer.consumer(fail);
            } else {
                if (StrUtil.isBlank(dto.getText())) {
                    return;
                }
                MessageInfo success = MessageInfo.success(
                        dto.getSid(), WsApiCodeEnum.VT, TranslationModeEnum.VT, TranslatorNameEnum.MICROSOFT.name(), System.currentTimeMillis(), dto, isLast
                );
                success.setLangId(dto.getSourceLangId());
                success.setTargetLangId(dto.getTranslationLangId());
                success.setSeq(seq);
                messageConsumer.consumer(success);
            }
        }
    }

    /**
     * 销毁缓存
     */
    public void close(String seq){
        vtldInstanceCache.invalidate(seq);
        MicrosoftCompatibles.removeReverseLangCache(seq);
    }

    /**
     * 连接从使用中移除，并回归到连接池中
     */
    private void removalServerListener(RemovalNotification<String, MicrosoftVTLDServer> notification) {
        log.info("微软连接回收：{}", notification.getKey());
        MicrosoftVTLDServer subscriber = notification.getValue();
        try {
            subscriber.close(notification.getKey());
        } catch (Exception e) {
            log.error("回收微软连接异常：", e);
        }
    }
}
