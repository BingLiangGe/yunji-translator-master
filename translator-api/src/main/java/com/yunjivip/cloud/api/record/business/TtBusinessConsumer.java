package com.yunjivip.cloud.api.record.business;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.record.AsyncTtRecordComponent;
import com.yunjivip.cloud.api.vo.TranslationVO;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.service.trans.TransMonitorLogDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Tt消费者
 *
 * @author: X-TAN
 * @date: 2021-05-14 14:26
 */
@Slf4j
@Service
public class TtBusinessConsumer implements BusinessConsumer {

    @Autowired
    private AsyncTtRecordComponent asyncTtRecordComponent;

    @DubboReference
    private TransMonitorLogDubboService transMonitorLogDubboService;

    @Override
    public void consumer(MessageInfo messageInfo) {
        log.info("[TT] ->> 保存记录，并移除缓存");
        TransMonitorRecordVO record = new TransMonitorRecordVO();
        record.setTag(messageInfo.getTag());
        record.setAction(messageInfo.getAction());
        JSONObject channels = new JSONObject();
        channels.put("TT", messageInfo.getChannelCode());
        record.setChannels(channels.toJSONString());
        record.setFromId(messageInfo.getFrom());
        record.setToId(messageInfo.getTofrom());
        record.setTtConsumeTime(messageInfo.getTime());
        if (!messageInfo.isSuccess()) {
            record.setTtResponse(Response.fail(ResponseStatus.TT_NOT_FOUND, messageInfo.getMsg()).toJSONString());
            record.setMessage(messageInfo.getMsg());
            record.setStatus(-1);
        }else{
            record.setTtResponse(Response.ok(TranslationVO.builder(messageInfo.getSid(), messageInfo.getToText())).toJSONString());
            record.setStatus(1);
        }
        transMonitorLogDubboService.saveMonitorRecord(record);
        //移除该请求所有的缓存
        asyncTtRecordComponent.saveRecordAndRemoveCache(messageInfo);
    }
}
