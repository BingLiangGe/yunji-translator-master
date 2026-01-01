package com.yunjivip.cloud.admin.dubbo.record;

import com.yunjivip.cloud.admin.mapper.record.TtsDictionaryRepository;
import com.yunjivip.cloud.admin.model.record.TtsDictionary;
import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.dubbo.po.record.TtsDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtsDictionaryDubboService;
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
public class TtsDictionaryDubboServiceImpl implements TtsDictionaryDubboService {

    @Autowired
    private TtsDictionaryRepository ttsDictionaryRepository;

    @Override
    public Boolean insert(TtsDictionaryDubboPO dictionary) {
        try {
            TtsDictionary ttsDictionary = new TtsDictionary();
            BeanUtils.copyProperties(dictionary, ttsDictionary);
            ttsDictionary.setId(String.format("%d-%s", dictionary.getTo(), MD5.MD5Encode(dictionary.getContent())));
            ttsDictionary.setCreateTime(LocalDateTime.now());
            //ttsDictionaryRepository.insert(ttsDictionary);
            return Boolean.TRUE;
        } catch (Exception e) {
            log.error("保存tt翻译记录异常：", e);
        }
        return Boolean.FALSE;
    }


    @Override
    public TtsDictionaryDubboPO findById(Integer to, String content) {
        Optional<TtsDictionary> byId = ttsDictionaryRepository.findById(String.format("%d-%s", to, MD5.MD5Encode(content)));
        return byId.map(item -> {
            TtsDictionaryDubboPO po = new TtsDictionaryDubboPO();
            BeanUtils.copyProperties(item, po);
            return po;
        }).orElse(null);
    }
}
