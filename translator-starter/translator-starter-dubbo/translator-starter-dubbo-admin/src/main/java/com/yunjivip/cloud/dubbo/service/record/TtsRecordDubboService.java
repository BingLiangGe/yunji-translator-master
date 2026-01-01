package com.yunjivip.cloud.dubbo.service.record;

import com.yunjivip.cloud.dubbo.po.record.TtsRecordDubboPO;

/**
 * tts合成记录DB远程操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:41
 */
public interface TtsRecordDubboService {

    Boolean insert(TtsRecordDubboPO record);

}
