package com.yunjivip.cloud.starter.provider.iflytek;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import lombok.extern.log4j.Log4j2;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 科大讯飞ASR-WS连接监听器
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Log4j2
public class IflytekAsrWebSocketListener extends WebSocketListener {

    private final IflytekAsrSubscriber subscriber;

    private final List<String> resultList = new ArrayList<>();

    IflytekAsrWebSocketListener(IflytekAsrSubscriber subscriber) {
        this.subscriber = subscriber;
    }

    @Override
    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
        JSONObject resultJson = JSON.parseObject(text);
        if (0 != resultJson.getInteger("code")) {
            log.info("科大讯飞[ASR]识别 -> 失败，返回消息为：{}", resultJson.getString("message"));
            return;
        }
        JSONObject dataResult = resultJson.getJSONObject("data").getJSONObject("result");
        Integer status = resultJson.getJSONObject("data").getInteger("status");
        getTextList(dataResult);
        boolean isLast = false;
        if (!CollectionUtils.isEmpty(resultList)) {
            MessageInfo messageInfo = new MessageInfo();
            messageInfo.setSuccess(true);
            messageInfo.setAction(subscriber.getAction());
            messageInfo.setMode(TranslationModeEnum.ASR.name());
            messageInfo.setSid(subscriber.getSid());
            messageInfo.setSegId(dataResult.getInteger("sn"));
            messageInfo.setData(subscriber.getResult().toString() + String.join(StringUtils.EMPTY, resultList));
            messageInfo.setChannelCode(TranslatorNameEnum.IFLYTEK.name());
            messageInfo.setLangId(subscriber.getStartDto().getLangId());
            messageInfo.setLast(status == 2 && dataResult.getBoolean("ls"));
            isLast = messageInfo.isLast();
            subscriber.getInitDto().getMessageConsumer().consumer(messageInfo);
        }
        //  如果是已经结束了的话，就调用结束回调
        if (isLast) {
            subscriber.getInitDto().getEndCallback().accept(subscriber.getSid());
        }
        super.onMessage(webSocket, text);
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

    /**
     * 组装返回结果
     *
     * @param dataResult
     * @return
     */
    private List<String> getTextList(JSONObject dataResult) {
        List<String> newResultList = dataResult.getJSONArray("ws").stream()
                .map(item -> (JSONObject) item)
                .map(item -> (JSONObject) item.getJSONArray("cw").get(0))
                .map(item -> item.getString("w"))
                .collect(Collectors.toList());
        String pgs = dataResult.getString("pgs");
        boolean replace = "rpl".equals(pgs);

        if (!replace) {
            if (resultList.isEmpty()) {
                // 第一次
                resultList.addAll(newResultList);
            }else {
                // 断句
                subscriber.getResult().append(String.join("", resultList));
                resultList.clear();
                resultList.addAll(newResultList);
            }
        }
        // 中间替换
        if (replace) {
            resultList.clear();
            resultList.addAll(newResultList);
        }
        return resultList;
    }

}
