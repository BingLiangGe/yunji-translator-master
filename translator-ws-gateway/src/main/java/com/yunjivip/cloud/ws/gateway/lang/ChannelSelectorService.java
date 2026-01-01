package com.yunjivip.cloud.ws.gateway.lang;

import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.model.selector.*;

/**
 * 语言远程服务接口
 */
public interface ChannelSelectorService{

    /**
     * 语音识别选择器
     */
    AsrChannelSelectorVO asrChannelSelector(String seq, Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, Session session);

    /**
     * 文本翻译选择器
     */
    TtChannelSelectorVO ttChannelSelector(String seq, Integer from, Integer to, Session session);

    /**
     * 文本翻译选择器
     */
    VtChannelSelectorVO vtChannelSelector(Integer from, Integer to, String tag, String seq, String voiceFormat, String ttsFormat, AsrExtraParams extraParams, Session session);

    /**
     * 语音合成选择器
     */
    TtsChannelSelectorVO ttsChannelSelector(Integer to, String ttsFormat, String seq, Session session);

    /**
     * 语音识别加翻译选择器
     */
    AtChannelSelectorVO atChannelSelector(String seq, Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, Session session);

    /**
     * 对话翻译选择器
     */
    AtsChannelSelectorVO atsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session);

    /**
     * 切片模式的对话翻译选择器
     */
    MatsChannelSelectorVO matsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session);

    /**
     * 同声传译选择器
     */
    SatsChannelSelectorVO satsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session);

    /**
     * 翻译转音频
     */
    TsChannelSelectorVO tsChannelSelector(Integer from, Integer to, String ttsFormat, String seq,Session session);

    /**
     * 对话翻译选择器（IM）
     */
    CtChannelSelectorVO ctChannelSelector(Integer from, String asrFormat, AsrExtraParams extraParams, String seq, Session session);
}
