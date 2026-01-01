package com.yunjivip.cloud.ws.gateway.components.record;

import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.TtCache;
import com.yunjivip.cloud.ws.gateway.model.response.TtResponse;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * tt记录工具类
 *
 * @author: X-TAN
 * @date: 2021-05-27 14:23
 */
@Component
public class TtRecordComponent {

    @Autowired
    private TtCache ttCache;

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    /**
     * 保存tt的翻译结果
     *
     * @param session         客户端通道对象
     * @param response        返回给客户端的结果内容
     * @param time            翻译时间（第三方请求耗时）
     * @param isNewDictionary 是否为新录入的字典记录（content与result从未有过该翻译的内容）
     */
    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(Session session, String channelCode, TtResponse response, long time, boolean isNewDictionary) {
        ttRecordDubboService.insert(TtRecordDubboPO.builder(
                        time,
                        response.getAction().name(),
                        response.getFrom(),
                        response.getTo(),
                        channelCode,
                        response.getSid(),
                        response.getSeq(),
                        response.getSourcesText(),
                        response.getText(),
                        session.getIp(),
                        session.getAppId(),
                        session.getTag()
                )
        );
        if (isNewDictionary && StringUtils.isNotBlank(response.getText())) {
            saveDictionary(response.getFrom(), response.getTo(), channelCode, response.getSourcesText(), response.getText());
        }
        ttCache.remove(response.getSid());
    }

    /**
     * 保存为新的字典记录
     *
     * @param from        源语言id
     * @param to          目标语言id
     * @param channelCode 通道code
     * @param content     源语言内容
     * @param result      目标文本翻译结果
     */
    protected void saveDictionary(Integer from, Integer to, String channelCode, String content, String result) {
        if (ttDictionaryDubboService.findById(from, to, content) == null) {
            TtDictionaryDubboPO po = new TtDictionaryDubboPO();
            po.setContent(content);
            po.setResult(result);
            po.setFrom(from);
            po.setTo(to);
            po.setChannelCode(channelCode);
            po.setCreateTime(LocalDateTime.now());
            ttDictionaryDubboService.insert(po);
        }
    }
}
