package com.yunjivip.cloud.admin.dubbo.record;

import com.yunjivip.cloud.admin.mapper.record.TtDictionaryRepository;
import com.yunjivip.cloud.admin.model.record.TtDictionary;
import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Tt翻译记录DB远程操作接口实现
 *
 * @author: X-TAN
 * @date: 2021-05-26 12:53
 */
@Slf4j
@Service
@DubboService
public class TtDictionaryDubboServiceImpl implements TtDictionaryDubboService {

    @Autowired
    private TtDictionaryRepository ttDictionaryRepository;

    @Override
    public Boolean insert(TtDictionaryDubboPO dictionary) {
        try {
            TtDictionary ttDictionary = new TtDictionary();
            BeanUtils.copyProperties(dictionary, ttDictionary);
            ttDictionary.setId(String.format("%d-%d-%s", dictionary.getFrom(), dictionary.getTo(), MD5.MD5Encode(dictionary.getContent())));
            ttDictionary.setCreateTime(LocalDateTime.now());
            //ttDictionaryRepository.insert(ttDictionary);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("保存tt翻译记录异常：", e);
        }
        return Boolean.FALSE;
    }


    @Override
    public TtDictionaryDubboPO findById(Integer from, Integer to, String content) {
        Optional<TtDictionary> byId = ttDictionaryRepository.findById(String.format("%d-%d-%s", from, to, MD5.MD5Encode(content)));
        return byId.map(item -> {
            TtDictionaryDubboPO po = new TtDictionaryDubboPO();
            BeanUtils.copyProperties(item, po);
            return po;
        }).orElse(null);
    }
}
