package com.yunjivip.cloud.api.record.business;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.record.AsyncAsrRecordComponent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Asr消费者
 *
 * @author: X-TAN
 * @date: 2021-05-11 11:01
 */
@Slf4j
@Component
public class AsrBusinessConsumer implements BusinessConsumer {

    @Autowired
    private AsyncAsrRecordComponent asyncAsrRecordComponent;

    @Override
    public void consumer(MessageInfo messageInfo) {
        //后台生成的唯一标识
        String sid = messageInfo.getSid();
        messageInfo.setSid(sid);
        if (!messageInfo.isSuccess()) {
            //保存识别记录
            asyncAsrRecordComponent.saveRecordAndRemoveCache(messageInfo);
            return;
        }
        asyncAsrRecordComponent.saveRecordAndRemoveCache(messageInfo);
    }

}
