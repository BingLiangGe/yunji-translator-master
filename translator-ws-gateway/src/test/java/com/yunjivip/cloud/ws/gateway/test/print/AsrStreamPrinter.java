package com.yunjivip.cloud.ws.gateway.test.print;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.math.BigInteger;

@Slf4j(topic = "AsrStreamPrinter")
public class AsrStreamPrinter {

    private static final String NORM_TIME_PATTERN = "HH:mm:ss.SSS";
    private volatile static AsrMessage previous_first;
    private volatile static AsrMessage previous;
    public static long startTime;

    public static void receive(String message) {
        JSONObject json = JSON.parseObject(message);
        String action = json.getString("action");
        if (StrUtil.isBlank(action)) {
            log.info(message);
            return;
        }
        WsApiCodeEnum codeEnum = WsApiCodeEnum.valueOf(action.toUpperCase());
        if (ArrayUtil.contains(new WsApiCodeEnum[]{
                WsApiCodeEnum.ASR, WsApiCodeEnum.ATS, WsApiCodeEnum.SATS
                }, codeEnum)) {
            try {
                AsrMessage asrMessage = json.toJavaObject(AsrMessage.class);
                if (asrMessage.getCode() != 0) {
                    System.out.format("%s %s\n", DateUtil.date().toString(NORM_TIME_PATTERN), message);
                    return;
                }
                if (previous == null) {
                    previous_first = asrMessage;
                    previous = asrMessage;
                    if (asrMessage.getStep() == TranslationModeEnum.ASR) {
                        System.out.format("%s %-11s: %s", DateUtil.date(asrMessage.getRecognizeStartTime()).toString(NORM_TIME_PATTERN),
                                " ASR["+ asrMessage.getFrom() +"]", asrMessage.getText());
                    } else {
                        System.out.format("%s %s", DateUtil.date().toString(NORM_TIME_PATTERN), message);
                    }
                } else {
                    if (asrMessage.getAsrSid().equals(previous.getAsrSid())) {
                        if (previous.getStep() == asrMessage.getStep() && asrMessage.getStep() == TranslationModeEnum.ASR) {
                            if (asrMessage.getText().length() > previous.getText().length()) {
                                System.out.print("\r");
                                System.out.format("%s %-11s: %s", DateUtil.date(previous_first.getRecognizeStartTime()).toString(NORM_TIME_PATTERN),
                                        " ASR["+ asrMessage.getFrom() +"]", asrMessage.getText());
                            }
                        } else if (asrMessage.getStep() == TranslationModeEnum.TT) {
                            System.out.println();
                            System.out.format("%s %-11s: %s%n", DateUtil.date().toString(NORM_TIME_PATTERN),
                                    " TT["+ asrMessage.getTo() +"]", asrMessage.getText());
                        } else if (asrMessage.getStep() == TranslationModeEnum.TTS) {
                            System.out.format("%s %-11s: %s%n", DateUtil.date().toString(NORM_TIME_PATTERN),
                                    " TTS["+ asrMessage.getTo() +"]", asrMessage.getUrl());
                        }
                        previous = asrMessage;
                    } else {
                        System.out.println();
                        previous = null;
                    }
                }
            } catch (Exception e) {
                log.error("previous: {}, message: {}", previous, e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @Data
    public static class AsrMessage {
        private static final BigInteger timeUnit = BigInteger.valueOf(10_000);
        private Integer code;
        private String asrSid;
        private Integer from;
        private Integer to;
        private Boolean isLast;
        private String text;
        private TranslationModeEnum step;
        private BigInteger duration;
        private BigInteger offset;
        private String url;

        public Long getRecognizeStartTime() {
            return startTime + offset.divide(timeUnit).longValue();
        }

        public Long getRecognizeEndTime() {
            return getRecognizeStartTime() + duration.divide(timeUnit).longValue();
        }
    }
}
