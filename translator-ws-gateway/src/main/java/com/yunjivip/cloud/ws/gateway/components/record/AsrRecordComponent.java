package com.yunjivip.cloud.ws.gateway.components.record;

import com.yunjivip.cloud.dubbo.po.record.AsrRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.AsrRecordDubboService;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Asr记录工具类
 *
 * @author: X-TAN
 * @date: 2021-05-27 14:28
 */
@Component
public class AsrRecordComponent {

    @Autowired
    private AsrCache asrCache;

    @DubboReference
    private AsrRecordDubboService asrRecordDubboService;

    /**
     * 保存asr的识别结果
     * @param session  客户端通道
     * @param response 返回给客户端的结果内容
     * @param time     识别时间（从发送end到返回最终结果的时间）
     */
    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(Session session, String channelCode, AsrResponse response, long time) {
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
//        asrCache.remove(response.getSid());
    }
}
