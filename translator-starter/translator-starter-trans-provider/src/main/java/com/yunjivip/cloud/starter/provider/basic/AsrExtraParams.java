package com.yunjivip.cloud.starter.provider.basic;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONObject;
import com.hzh.natives.opus.AudioParams;

/**
 * AsrExtraParams ASR 扩展参数
 * <p>
 * Created by mike on 2025/06/26
 *
 * @see JSONObject
 */
public class AsrExtraParams extends JSONObject {

    // 音频参数
    private AudioParams audioParams;

    /**
     * 获取音频参数
     */
    public AudioParams getAudioParams() {
        if (this.audioParams == null) {
            AudioParams testParams = toJavaObject(AudioParams.class);
            if (ArrayUtil.isAllNotNull(testParams.getSampleRate(), testParams.getFrameSize(),
                    testParams.getChannels(), testParams.getPacketSize())) {
                this.audioParams = testParams;
            }
        }
        return this.audioParams;
    }

    /**
     * 静音分段超时/毫秒
     */
    public Integer getSegmentationSilenceTimeoutMs() {
        return getInteger("segmentationSilenceTimeoutMs");
    }

    /**
     * 初始静音超时，开始识别前最多等待说话时间
     */
    public Integer getInitialSilenceTimeoutMs() {
        return getInteger("initialSilenceTimeoutMs");
    }
}
