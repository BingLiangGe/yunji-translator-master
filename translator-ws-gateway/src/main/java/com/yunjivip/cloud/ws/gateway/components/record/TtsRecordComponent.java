package com.yunjivip.cloud.ws.gateway.components.record;

import com.yunjivip.cloud.dubbo.po.record.TtsDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtsRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtsDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtsRecordDubboService;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.TtsCache;
import com.yunjivip.cloud.ws.gateway.model.response.TtsResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * Tts记录工具类
 *
 * @author: X-TAN
 * @date: 2021-05-27 14:27
 */
@Component
public class TtsRecordComponent {

    @Autowired
    private TtsCache ttsCache;

    @DubboReference
    private TtsRecordDubboService ttsRecordDubboService;

    @DubboReference
    private TtsDictionaryDubboService ttsDictionaryDubboService;

    /**
     * 保存asr的识别结果
     *
     * @param session         客户端通道对象
     * @param response        返回给客户端的结果内容
     * @param time            音频合成时间（第三方访问耗时）
     * @param isNewDictionary 是否为新录入的字典记录（content与url从未有过该音频合成的内容）
     */
    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(Session session, String channelCode, TtsResponse response, long time, boolean isNewDictionary) {
        ttsRecordDubboService.insert(TtsRecordDubboPO.builder(
                        time,
                        response.getAction().name(),
                        channelCode,
                        response.getSid(),
                        response.getSeq(),
                        response.getTo(),
                        response.getText(),
                        response.getUrl(),
                        session.getIp(),
                        session.getAppId(),
                        session.getTag()
                )
        );
        if (isNewDictionary && StringUtils.isNotBlank(response.getUrl())) {
            saveDictionary(response.getTo(), channelCode, response.getText(), response.getUrl());
        }
        ttsCache.remove(response.getSid());
    }

    /**
     * 保存为新的字典记录
     *
     * @param to          目标语言id
     * @param channelCode 通道code
     * @param content     源语言内容
     * @param url         音频合成地址
     */
    protected void saveDictionary(Integer to, String channelCode, String content, String url) {
        if (ttsDictionaryDubboService.findById(to, content) == null) {
            TtsDictionaryDubboPO po = new TtsDictionaryDubboPO();
            po.setContent(content);
            po.setUrl(url);
            po.setTo(to);
            po.setChannelCode(channelCode);
            po.setCreateTime(LocalDateTime.now());
            ttsDictionaryDubboService.insert(po);
        }
    }

}
