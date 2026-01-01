package com.yunjivip.cloud.ws.gateway.test.asr;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.ByteArrayUtil;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.springframework.http.HttpStatus;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/11 21:59
 * @Version: 1.0
 */
@Slf4j
public class WebSocketATSTestV1 {

    @SneakyThrows
    public static void main(String[] args) {
        ControlDTO dto = new ControlDTO();
        dto.setAction("ats");
        dto.setSeq(SnowFlake.nextId()+"");
        StringMsgDTO atsModel = new StringMsgDTO();
        atsModel.setFromId(122L);
        atsModel.setToId(26L);
        dto.setFlag("start");
        dto.setReturnDataType("URL");
        dto.setData(atsModel);
        //dto.setReceiver("123050610170001");
        dto.setAsrAudioFormat("pcm");
        dto.setTtsAudioFormat("mp3");
        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            final ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                log.info(text);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                super.onMessage(webSocket, bytes);
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                super.onClosing(webSocket, code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                super.onClosed(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
        //WebSocket webSocket = OkUtil.instance("ws://testhktransws.yunjivip.cn?deviceTag=862515545606669").initWs(listener);
        WebSocket webSocket = OkUtil.instance("ws://wshk.yunjivip.cn?imei=860220120301024&mode=direct&vs=v1.0.0&binary=true&sdkType=device&sign=cfc34f643408b7d0384aa1beac21da913b8546bd1e67e18506b7ca033baf15d520f8396dba2b3eff2541bcf8faed30d0e24c513ad802145821f4b9201e86d9f9a1b99f321e38284471b272bbf28868c3a55d141746e11e9b6cd7e2d70b513ff247abab9b71f936f26872b11e1b27f988b6125fa47560da7c1fc13c95d450fe564de9819ca8ad1c01848cc57ff974ab294093164356c59881a23015b087f393f926d1b288acc2e212b2bee0b0f41f80db5251f8fc7a7c811051bcc2ff0937d548aeb92fbe88aced6f113d40e48d88ff29ce8ab5f43079a798894c1de8e931d9ee28606062b7ad63c933966737a4a8cfb2e172c8505085ddba7d74feea7d69618f787c7159227e23504fb346568663cb382a61374972caa348af65e7bf9dffa3d5b28ecd52e4cf9a5f2cb797b8bc3c8d11df3f71ed0221463e02c82ecc9e00e8a6d9b4cc26d6e95d4f229ef838ef1c73f0209fc6150a4b9aefb23f98372e793399c372986efacf66c6f47939e9eef59a2c").initWs(listener);
        webSocket.send(JSON.toJSONString(dto));
        log.info(JSON.toJSONString(dto));
        Thread.sleep(5000);
        FileInputStream fileInputStream = new FileInputStream("/Users/tanx/Desktop/2.pcm");
        byte[] bytes = new byte[1024];
        try {
            while (-1 != fileInputStream.read(bytes)) {
                dto.setFlag("doing");
                atsModel.setData(ByteArrayUtil.byteArrayToHexString(bytes));
                dto.setData(atsModel);
                webSocket.send(JSON.toJSONString(dto));
                Thread.sleep(20);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        dto.setFlag("end");
        atsModel.setData(null);
        dto.setData(atsModel);
        log.info("end");
        webSocket.send(JSONObject.toJSONString(dto));
    }

    /**
     * websocket 数据包装
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ControlDTO implements Serializable {

        /**
         * 默认响应这个字段为成功
         */
        private Integer code = HttpStatus.OK.value();

        /**
         * 默认响应这个字段为成功
         */
        private String msg;

        /**
         * 操作类型
         */
        private String action;

        private StringMsgDTO data;

        /**
         * 标记，在上送asr和ocr的操作的时候，会有start/doing/end类型
         */
        private String flag;


        /**
         * request,response
         */
        private String method;

        /**
         * 时间戳和设备标记，用下划线分割
         */
        private String seq;

        /**
         * 是否加密
         */
        private Boolean isEncrypt;

        /**
         * 音频流格式 例如（wav,mp3）
         */
        private String ttsAudioFormat;

        /**
         * asr音频流格式 例如（wav,mp3,pcm,opus）
         */
        private String asrAudioFormat;

        /**
         * tts返回音频的方式 stream-返回hex字符串流 url-返回音频公网访问地址
         */
        private String returnDataType = "stream";

        /**
         * 接收者DeviceTag
         */
        private String receiver;

    }

    @Data
    @Builder(toBuilder = true)
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StringMsgDTO implements Serializable {

        /**
         * 传输内容，tts的时候 这里是HEX字符串
         */
        private String data;

        private Long fromId;

        private Long toId;

        /**
         * 快捷用语data
         */
        private String quickData;

        /**
         * 语言顺序
         */
        private Integer segId;

        /**
         * 源语言
         */
        private String aim;

        /**
         * 是否已经修正完成
         */
        private Boolean partial;
    }
}

