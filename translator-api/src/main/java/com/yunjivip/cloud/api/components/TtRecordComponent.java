package com.yunjivip.cloud.api.components;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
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
public class TtRecordComponent {

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @Async("saveRecordExecutor")
    public void saveRecordAndRemoveCache(String sid, ApiAuthEntity auth, String text, String targetText, Integer from, Integer to, long time, boolean isNewDictionary, boolean batch,String seq,String channelCode) {
        TtRecordDubboPO po = TtRecordDubboPO.builder(
                time,
                TranslationModeEnum.TT.name(),
                from,
                to,
                channelCode,
                sid,
                seq,
                text,
                targetText,
                auth.getIp(),
                auth.getAppBizId(),
                auth.getTag()
        );
        po.setBatch(batch);
        //保存记录
        ttRecordDubboService.insert(po);
        //保存字典
        if (isNewDictionary && StringUtils.isNotBlank(targetText)) {
            saveDictionary(from, to, channelCode, text, targetText, batch);
        }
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
    public void saveDictionary(Integer from, Integer to, String channelCode, String content, String result, boolean batch) {
        if(ttDictionaryDubboService.findById(from, to, content) == null){
            log.info("开始保存TT字典");
            TtDictionaryDubboPO po = new TtDictionaryDubboPO();
            po.setContent(content);
            po.setResult(result);
            po.setFrom(from);
            po.setTo(to);
            po.setBatch(batch);
            po.setChannelCode(channelCode);
            po.setCreateTime(LocalDateTime.now());
            ttDictionaryDubboService.insert(po);
        }
    }
}
