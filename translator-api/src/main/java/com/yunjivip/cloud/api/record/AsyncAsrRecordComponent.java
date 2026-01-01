package com.yunjivip.cloud.api.record;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.dubbo.po.record.AsrRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.AsrRecordDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Asr记录工具类
 *
 * @author: X-TAN
 * @date: 2021-05-27 14:28
 */
@Component
public class AsyncAsrRecordComponent {

    @DubboReference
    private AsrRecordDubboService asrRecordDubboService;

    /**
     * 保存asr的识别结果
     *
     * @param messageInfo  保存对象
     */
    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(MessageInfo messageInfo) {
        //保存记录
        asrRecordDubboService.insert(AsrRecordDubboPO.builder(
                messageInfo.getTime(),
                messageInfo.getAction(),
                messageInfo.getFrom(),
                messageInfo.getChannelCode(),
                messageInfo.getSid(),
                null,
                messageInfo.getData(),
                messageInfo.getIp(),
                messageInfo.getAppBizId(),
                messageInfo.getTag()
                )
        );
    }

}
