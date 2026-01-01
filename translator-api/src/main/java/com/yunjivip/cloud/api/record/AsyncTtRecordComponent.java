package com.yunjivip.cloud.api.record;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.po.record.TtRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * tt记录工具类
 *
 * @author: X-TAN
 * @date: 2021-05-27 14:23
 */
@Slf4j
@Component
public class AsyncTtRecordComponent {

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    /**
     * 保存tt的翻译结果
     *
     * @param messageInfo         保存对象
     */
    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(MessageInfo messageInfo) {
        if(StringUtils.isBlank(messageInfo.getText())){
            return;
        }
        //保存记录
        ttRecordDubboService.insert(TtRecordDubboPO.builder(
                messageInfo.getTime(),
                messageInfo.getAction(),
                messageInfo.getFrom(),
                messageInfo.getTofrom(),
                messageInfo.getChannelCode(),
                messageInfo.getSid(),
                null,
                messageInfo.getText(),
                messageInfo.getToText(),
                messageInfo.getIp(),
                messageInfo.getAppBizId(),
                messageInfo.getTag()
                )
        );
        //保存字典
        if (messageInfo.isNewDictionary() && StringUtils.isNotBlank(messageInfo.getText()))
            saveDictionary(messageInfo.getFrom(), messageInfo.getTofrom(), messageInfo.getChannelCode(), messageInfo.getText(), messageInfo.getToText());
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
        if(ttDictionaryDubboService.findById(from, to, content) == null){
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
