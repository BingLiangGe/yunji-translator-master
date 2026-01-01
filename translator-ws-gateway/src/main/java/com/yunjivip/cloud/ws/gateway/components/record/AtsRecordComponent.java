package com.yunjivip.cloud.ws.gateway.components.record;

import com.yunjivip.cloud.dubbo.po.record.AsrRecordDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtsRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.AsrRecordDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtsRecordDubboService;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.AtsCache;
import com.yunjivip.cloud.ws.gateway.model.response.AtResponse;
import com.yunjivip.cloud.ws.gateway.model.response.AtsResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * ats工具类
 *
 * @author: X-TAN
 * @date: 2021-05-26 18:06
 */
@Slf4j
@Component
public class AtsRecordComponent {

    @Autowired
    private AtsCache atsCache;

    @Autowired
    private TtsRecordComponent ttsRecordComponent;

    @Autowired
    private TtRecordComponent ttRecordComponent;

    @DubboReference
    private AsrRecordDubboService asrRecordDubboService;

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @DubboReference
    private TtsRecordDubboService ttsRecordDubboService;

    /**
     * 保存asr的识别结果
     * @param session     客户端通道
     * @param response    返回给客户端的结果内容
     * @param channelCode 第三方通道标识
     * @param time        识别时间（从发送end到返回最终结果的时间【第三方访问耗时】）
     */
    @Async("saveRecordExecutor")
    public void saveAsrRecord(Session session, AtsResponse response, String channelCode, long time) {
        asrRecordDubboService.insert(AsrRecordDubboPO.builder(
                        time,
                        response.getAction().name(),
                        response.getFrom(),
                        channelCode,
                        response.getSid(),
                        response.getSeq(),
                        response.getText(),
                        session.getIp(),
                        session.getAppId(),
                        session.getTag()
                )
        );
    }

    /**
     * 保存asr的识别结果
     * @param session     客户端通道
     * @param response    返回给客户端的结果内容
     * @param channelCode 第三方通道标识
     * @param time        识别时间（从发送end到返回最终结果的时间【第三方访问耗时】）
     */
    @Async("saveRecordExecutor")
    public void saveAsrRecord(Session session, AtResponse response, String channelCode, long time) {
        asrRecordDubboService.insert(AsrRecordDubboPO.builder(
                        time,
                        response.getAction().name(),
                        response.getFrom(),
                        channelCode,
                        response.getSid(),
                        response.getSeq(),
                        response.getText(),
                        session.getIp(),
                        session.getAppId(),
                        session.getTag()
                )
        );
    }

    /**
     * 保存tt的翻译结果
     * @param session         客户端通道对象
     * @param response        返回给客户端的结果内容
     * @param channelCode     翻译通道标识
     * @param time            翻译时间（第三方访问耗时）
     * @param isNewDictionary 是否为新录入的字典记录（content与result从未有过该翻译的内容）
     */
    @Async("saveRecordExecutor")
    public void saveTtRecord(Session session, AtsResponse response, String channelCode, long time, boolean isNewDictionary) {
        TtRecordDubboPO record = TtRecordDubboPO.builder(
                time,
                response.getAction().name(),
                response.getFrom(),
                response.getTo(),
                channelCode,
                response.getSid(),
                response.getSeq(),
                response.getTtSourcesText(),
                response.getText(),
                session.getIp(),
                session.getAppId(),
                session.getTag()
        );
        ttRecordDubboService.insert(record);
        if (isNewDictionary && record.getStatus()) {
            ttRecordComponent.saveDictionary(record.getFrom(), record.getTo(), channelCode, record.getContent(), record.getResult());
        }
    }

    /**
     * 保存tt的翻译结果
     * @param session         客户端通道对象
     * @param response        返回给客户端的结果内容
     * @param channelCode     翻译通道标识
     * @param time            翻译时间（第三方访问耗时）
     * @param isNewDictionary 是否为新录入的字典记录（content与result从未有过该翻译的内容）
     */
    @Async("saveRecordExecutor")
    public void saveTtRecord(Session session, AtResponse response, String channelCode, long time, boolean isNewDictionary) {
        TtRecordDubboPO record = TtRecordDubboPO.builder(
                time,
                response.getAction().name(),
                response.getFrom(),
                response.getTo(),
                channelCode,
                response.getSid(),
                response.getSeq(),
                response.getTtSourcesText(),
                response.getText(),
                session.getIp(),
                session.getAppId(),
                session.getTag()
        );
        ttRecordDubboService.insert(record);
        if (isNewDictionary && record.getStatus()) {
            ttRecordComponent.saveDictionary(record.getFrom(), record.getTo(), channelCode, record.getContent(), record.getResult());
        }
    }

    /**
     * 保存tts的音频合成结果
     * @param session         客户端通道
     * @param response        返回给客户端的结果内容
     * @param channelCode     翻译通道code
     * @param time            合成时间（第三方访问耗时）
     * @param isNewDictionary 是否为新录入的字典记录（content与url从未有过该音频合成的内容）
     * @param dc              是否开启动态修正
     */
    @Async("saveRecordExecutor")
    public void saveTtsRecord(Session session, AtsResponse response, String channelCode, long time, boolean isNewDictionary, Boolean dc) {
        TtsRecordDubboPO record = TtsRecordDubboPO.builder(
                time,
                response.getAction().name(),
                channelCode,
                response.getSid(),
                response.getSeq(),
                response.getTo(),
                response.getTtsText(),
                response.getUrl(),
                session.getIp(),
                session.getAppId(),
                session.getTag()
        );
        ttsRecordDubboService.insert(record);
        if (isNewDictionary && record.getStatus()) {
            ttsRecordComponent.saveDictionary(record.getTo(), channelCode, record.getContent(), record.getUrl());
        }
        if (!Boolean.TRUE.equals(dc)) {
            atsCache.remove(response.getSid());
        }
    }
}
