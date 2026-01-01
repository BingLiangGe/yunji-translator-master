package com.yunjivip.cloud.ws.gateway.model.selector;

import cn.hutool.core.collection.CollUtil;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @author snh
 * @description: TODO
 * @date 2021/9/10
 */
@Data
public class SatsChannelSelectorVO implements Serializable {

    private AsrChannelSelectorVO asr;

    private TtChannelSelectorVO tt;

    private TtsChannelSelectorVO tts;
}
