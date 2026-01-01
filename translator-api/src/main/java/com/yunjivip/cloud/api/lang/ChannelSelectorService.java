package com.yunjivip.cloud.api.lang;

import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtsChannelSelectorVO;

/**
 * 语言远程服务接口
 *
 * @author: X-TAN
 * @date: 2021-05-10 21:04
 */
public interface ChannelSelectorService{

    /**
     * 文本翻译选择器
     *
     * @param from 源语言id
     * @param to   目标语言id
     * @return
     */
    TtChannelSelectorVO ttChannelSelector(Integer from, Integer to);

    /**
     * 文本转语音选择器
     *
     * @param to   目标语言id
     * @param ttsFormat tts输出格式
     * @return
     */
    TtsChannelSelectorVO ttsChannelSelector(Integer to, String ttsFormat);

    /**
     * 语音识别选择器
     *
     * @param from      源语言id
     * @param asrFormat asr音频格式
     * @return
     */
    AsyncChannelSelectorVO asrChannelSelector(Integer from, String asrFormat);

}
