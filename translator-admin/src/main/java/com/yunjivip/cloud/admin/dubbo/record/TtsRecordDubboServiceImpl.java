package com.yunjivip.cloud.admin.dubbo.record;

import com.yunjivip.cloud.admin.mapper.record.TtsRecordRepository;
import com.yunjivip.cloud.admin.model.record.TtsRecord;
import com.yunjivip.cloud.dubbo.po.record.TtsRecordDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtsRecordDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Tts合成记录DB远程操作接口实现
 *
 * @author: X-TAN
 * @date: 2021-05-26 12:53
 */
@Slf4j
@Service
@DubboService
public class TtsRecordDubboServiceImpl implements TtsRecordDubboService {

    @Autowired
    private TtsRecordRepository ttsRecordRepository;

    @Override
    public Boolean insert(TtsRecordDubboPO record) {
        try {
            TtsRecord ttsRecord = new TtsRecord();
            BeanUtils.copyProperties(record, ttsRecord);
            ttsRecord.setCreateTime(LocalDateTime.now());
            //ttsRecordRepository.insert(ttsRecord);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("保存tts翻译记录异常：", e);
        }
        return Boolean.FALSE;
    }
}
