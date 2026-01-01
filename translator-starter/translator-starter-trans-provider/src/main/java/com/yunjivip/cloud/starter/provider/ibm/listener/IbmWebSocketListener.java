package com.yunjivip.cloud.starter.provider.ibm.listener;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.ibm.model.IBMAsrResponse;
import com.yunjivip.cloud.starter.provider.ibm.model.IBMAsrResult;
import com.yunjivip.cloud.starter.provider.ibm.client.IBMWebSocketClient;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/26
 */
@Slf4j
public class IbmWebSocketListener extends WebSocketListener {

    private IBMWebSocketClient client;


    public IbmWebSocketListener(IBMWebSocketClient client){
        this.client=client;
    }

    @Override
    public void onClosed(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
        log.info("IBM asr connect Closed.");
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onClosing(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
        log.info("IBM asr connect Closing.");
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onFailure(@NotNull WebSocket webSocket, @NotNull Throwable t, @Nullable Response response) {
        log.error("IBM asr connect Failure, message：{}",t.getMessage());
        t.printStackTrace();
        super.onFailure(webSocket, t, response);
    }

    @Override
    public void onMessage(@NotNull WebSocket webSocket,@NotNull String text) {
        log.info("ASR接收IBM响应消息：{}",text);
        super.onMessage(webSocket, text);
        IBMAsrResponse ibmAsrResponse = JSONObject.parseObject(text, IBMAsrResponse.class);
        log.info("ASR解析数据：{}",ibmAsrResponse);
        if(ibmAsrResponse==null){
            client.subscribe(
                    MessageInfo.fail(client.getSid(), client.getAction(), TranslationModeEnum.ASR, TranslatorNameEnum.IBM.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh())
            );
            return;
        }
        if(StringUtils.isNotBlank(ibmAsrResponse.getState())){
            return;
        }
        List<IBMAsrResult> results = ibmAsrResponse.getResults();
        if(results == null || StringUtils.isBlank(results.get(0).getAlternatives().get(0).getTranscript())){
            client.subscribe(
                    MessageInfo.fail(client.getSid(), client.getAction(), TranslationModeEnum.ASR, TranslatorNameEnum.IBM.name(), ResponseStatus.ASR_NOT_FOUND.reasonZh())
            );
            return;
        }
        String data=results.get(0).getAlternatives().get(0).getTranscript();
        boolean isFinal=results.get(0).isFinal();
        long time=System.currentTimeMillis();
        //client.subscribe(MessageInfo.success(client.getSid(),client.getAction(),TranslationModeEnum.ASR,TranslatorNameEnum.IBM.name(), data,time,isFinal));
    }



    @Override
    public void onOpen(WebSocket webSocket,Response response) {
        log.info("IBM asr websocket listener open.");
        super.onOpen(webSocket, response);
        client.setStart(true);
        client.isConnected(true,0,null);
//        client.
    }
}
