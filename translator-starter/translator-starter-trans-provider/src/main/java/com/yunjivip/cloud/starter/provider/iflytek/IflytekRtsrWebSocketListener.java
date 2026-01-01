package com.yunjivip.cloud.starter.provider.iflytek;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.ChineseDetectionUtil;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekRasrSubscriberInitDto;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVTResultDto;
import lombok.extern.log4j.Log4j2;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;

import java.math.BigInteger;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 科大讯飞ASR-WS连接监听器
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Log4j2
public class IflytekRtsrWebSocketListener extends WebSocketListener {

    private final IflytekRtsrSubscriber subscriber;

    private String sid = SnowFlake.nextStrId();

    Map<Integer, MessageInfo> transMap = Maps.newConcurrentMap();

    IflytekRtsrWebSocketListener(IflytekRtsrSubscriber subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
        JSONObject resultJson = JSON.parseObject(text);
        if (0 != resultJson.getInteger("code")) {
            log.info("科大讯飞[RASR]识别 -> 失败，返回消息为：{}", text);
            return;
        }
        String action = resultJson.getString("action");
        if (!"result".equals(action)) {
            return;
        }
        JSONObject data = resultJson.getJSONObject("data");
        String biz = data.getString("biz");
        IflytekRasrSubscriberInitDto initDto = subscriber.getInitDto();
        if ("trans".equals(biz)) {
            Integer segId = data.getInteger("segId");
            MessageInfo messageInfo = transMap.get(segId);
            if (messageInfo == null) {
                return;
            }
            messageInfo.setData(Optional.ofNullable(data.getString("src")).orElse(StringUtils.EMPTY));
            messageInfo.setTransData(Optional.ofNullable(data.getString("dst")).orElse(StringUtils.EMPTY)
                    // 去除从第一个字符开始的特殊符号和标点符号
                    .replaceFirst("^[^\\p{IsHan}\\w]+", "")
                    .trim()
            );
            subscriber.getInitDto().getMessageConsumer().consumer(convertMessageInfo(messageInfo));
            transMap.remove(segId);
            return;
        }
        data.forEach((lang, obj) -> {
            if (!lang.equals(initDto.getLanguageCode()) && !lang.equals(initDto.getTargetLanguageCode())) {
                return;
            }
            JSONObject st = ((JSONObject) obj).getJSONObject("st");
            String content = analysisResults(lang, st);
            Integer from = initDto.getLangId();
            Integer to = initDto.getTargetLangId();
            // 中到英出现识别英文，置换langId
            if (ChineseDetectionUtil.isItChineseToEnglish(initDto.getLangId(), initDto.getTargetLangId()) && -1 == ChineseDetectionUtil.isChinese(content)) {
                from = initDto.getTargetLangId();
                to = initDto.getLangId();
            }
            // 英到中出现识别中文，置换langId
            if (ChineseDetectionUtil.isItEnglishToChinese(initDto.getLangId(), initDto.getTargetLangId()) && 1 == ChineseDetectionUtil.isChinese(content)) {
                from = initDto.getTargetLangId();
                to = initDto.getLangId();
            }
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setSuccess(true);
            messageInfo.setSeq(subscriber.getSid());
            messageInfo.setAction(subscriber.getAction());
            messageInfo.setMode(subscriber.getMode());
            messageInfo.setSid(sid);
            messageInfo.setSegId(data.getInteger("seg_id"));
            messageInfo.setData(content);
            messageInfo.setLangId(from);
            messageInfo.setTargetLangId(to);
            messageInfo.setChannelCode(TranslatorNameEnum.IFLYTEK.name());
            messageInfo.setLast(st.getInteger("type") == 0);
            transMap.put(messageInfo.getSegId(), messageInfo);
            // 最后一句的拾音结果不进行推送，只放到翻译缓存中，等待翻译后才推送
            if (messageInfo.isLast()) {
                messageInfo.setData(content.replaceFirst("^[^\\p{IsHan}\\w]+", "").trim());
                this.sid = SnowFlake.nextStrId();
            } else {
                subscriber.getInitDto().getMessageConsumer().consumer(convertMessageInfo(messageInfo));
            }
        });
        super.onMessage(webSocket, text);
    }

    private MessageInfo convertMessageInfo(MessageInfo messageInfo) {
        MessageInfo copy = JSON.parseObject(JSON.toJSONString(messageInfo), MessageInfo.class);
        MicrosoftVTResultDto dto = new MicrosoftVTResultDto();
        dto.setOffset(BigInteger.valueOf(Long.parseLong(messageInfo.getSid())));
        dto.setText(messageInfo.getData());
        dto.setTranlText(messageInfo.getTransData());
        dto.setSourceLangId(messageInfo.getLangId());
        dto.setTranslationLangId(messageInfo.getTargetLangId());
        copy.setData(JSON.toJSONString(dto));
        copy.setTransData(messageInfo.getTransData());
        return copy;
    }

    @Override
    public void onOpen(@NotNull WebSocket webSocket, @NotNull Response response) {
        log.info("科大讯飞 -> WS -> 建立连接");
        subscriber.changeConnected(connected -> connected.compareAndSet(false, true));
    }

    @Override
    public void onClosing(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
        super.onClosing(webSocket, code, reason);
        subscriber.changeConnected(connected -> connected.compareAndSet(true, false));
    }

    @Override
    public void onClosed(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
        log.info("科大讯飞 -> WS -> 连接已关闭");
        super.onClosed(webSocket, code, reason);
        subscriber.changeConnected(connected -> connected.compareAndSet(true, false));

    }

    @Override
    public void onFailure(@NotNull WebSocket webSocket, @NotNull Throwable t, Response response) {
        log.error("科大讯飞 -> WS -> 连接异常：", t);
        super.onFailure(webSocket, t, response);
        subscriber.changeConnected(connected -> connected.compareAndSet(true, false));
    }

    // 把转写结果解析为句子
    private String analysisResults(String lang, JSONObject st) {
        try {
            JSONArray rtArr = st.getJSONArray("rt");
            return rtArr.stream().map(it -> (JSONObject) it)
                    .flatMap(rtObj -> rtObj.getJSONArray("ws").stream())
                    .map(it -> (JSONObject) it)
                    .flatMap(wsObj -> wsObj.getJSONArray("cw").stream())
                    .map(it -> (JSONObject) it)
                    .map(cwObj -> cwObj.getString("w"))
                    .collect(Collectors.joining(""))
                    // 去除从第一个字符开始的特殊符号和标点符号
                    .trim();
        } catch (Exception e) {
            log.error("解析异常: {} -> {}", lang, st, e);
        }
        return StringUtils.EMPTY;
    }
}
