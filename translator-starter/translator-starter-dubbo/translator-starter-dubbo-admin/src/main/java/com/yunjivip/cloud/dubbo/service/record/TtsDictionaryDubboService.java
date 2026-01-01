package com.yunjivip.cloud.dubbo.service.record;

import com.yunjivip.cloud.dubbo.po.record.TtsDictionaryDubboPO;

/**
 * tts合成字典DB远程操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:41
 */
public interface TtsDictionaryDubboService {

    Boolean insert(TtsDictionaryDubboPO dictionary);

    TtsDictionaryDubboPO findById(Integer to, String content);
}
