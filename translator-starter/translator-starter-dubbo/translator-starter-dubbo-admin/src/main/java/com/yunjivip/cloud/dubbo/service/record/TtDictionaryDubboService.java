package com.yunjivip.cloud.dubbo.service.record;

import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;

/**
 * tt翻译字典DB远程操作接口
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:41
 */
public interface TtDictionaryDubboService {

    Boolean insert(TtDictionaryDubboPO dictionary);

    TtDictionaryDubboPO findById(Integer from, Integer to, String content);
}
