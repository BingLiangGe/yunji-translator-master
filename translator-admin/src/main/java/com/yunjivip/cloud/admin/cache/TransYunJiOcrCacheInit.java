package com.yunjivip.cloud.admin.cache;

import com.yunjivip.cloud.admin.mapper.language.TransLangYunJiMapper;
import com.yunjivip.cloud.admin.model.trans.language.TransLangYunJi;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangYunJiVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author snh
 * @description: TODO 云集 ocr 缓存初始化
 * @date 2022/1/5
 */
@Component
public class TransYunJiOcrCacheInit {

    @Autowired
    private RedisTemplate<String,Object> redisTemplate;

    @Autowired
    private TransLangYunJiMapper transLangYunJiMapper;


    public void init(){
        redisTemplate.delete(RedisPrefixKey.TRANS_OCR_INFO);
        List<TransLangYunJi> transLangYunJis = transLangYunJiMapper.selectList(null);
        Map<Integer, TransLangYunJiVO> ocrMap = parseForMap(transLangYunJis);
        Set<Integer> hashKeys = ocrMap.keySet();
        hashKeys.forEach(hashKey ->{
            redisTemplate.opsForHash().put(RedisPrefixKey.TRANS_OCR_INFO,hashKey.toString(),ocrMap.get(hashKey));
        });
    }

    public Map<Integer,TransLangYunJiVO> parseForMap(List<TransLangYunJi> list){
        if(list==null || list.isEmpty()){
            return new HashMap<>();
        }
        Map<Integer,TransLangYunJiVO> map=new HashMap<>();
        list.stream().forEach(ocr ->{
            TransLangYunJiVO vo=new TransLangYunJiVO();
            BeanUtils.copyProperties(ocr,vo);
            map.put(ocr.getLangId(),vo);
        });
        return map;
    }
}
