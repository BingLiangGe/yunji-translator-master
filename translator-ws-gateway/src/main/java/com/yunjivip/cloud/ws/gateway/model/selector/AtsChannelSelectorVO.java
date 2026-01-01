package com.yunjivip.cloud.ws.gateway.model.selector;

import lombok.Data;

import java.io.Serializable;

/**
 * 通道选择结果
 *
 * @author: X-TAN
 * @date: 2021-05-11 22:00
 */
@Data
public class AtsChannelSelectorVO implements Serializable {

    private AsrChannelSelectorVO asr;

    private TtChannelSelectorVO tt;

    private TtsChannelSelectorVO tts;
}
