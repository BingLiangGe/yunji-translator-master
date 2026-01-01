package com.yunjivip.cloud.ws.gateway.model.selector;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/19
 */
@Data
public class MatsChannelSelectorVO implements Serializable {

    private AsrChannelSelectorVO asr;

    private TtChannelSelectorVO tt;

    private TtsChannelSelectorVO tts;

}
