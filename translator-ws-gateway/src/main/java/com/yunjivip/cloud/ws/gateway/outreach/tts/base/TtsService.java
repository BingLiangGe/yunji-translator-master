package com.yunjivip.cloud.ws.gateway.outreach.tts.base;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;

/**
 * 文字转语音服务实现
 *
 * @author: X-TAN
 * @date: 2021-05-19 16:27
 */
public interface TtsService {

    /**
     * 文字转语音
     *
     * @param action 接口标记
     * @param seq    请求唯一标识
     * @param text   请求合成文本
     * @param vo     选举的TTS语言支持对象
     */
    void textToVoice(WsApiCodeEnum action, String seq, String text, TtsChannelSelectorVO vo, Integer sound);

    /**
    * @Author ethon
    * @Description 则释放远程等待的连接
    * @Date 2023/10/9  5:27 PM
    **/
    void releaseConn(String sid);
}
