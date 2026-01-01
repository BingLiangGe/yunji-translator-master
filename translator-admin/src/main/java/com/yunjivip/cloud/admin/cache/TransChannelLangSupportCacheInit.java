package com.yunjivip.cloud.admin.cache;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.admin.mapper.language.*;
import com.yunjivip.cloud.admin.model.trans.language.*;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 所有第三方语言支持缓存提供
 *
 * @author: X-TAN
 * @date: 2021-05-11 17:47
 */
@Slf4j
@Component
public class TransChannelLangSupportCacheInit {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TransLangNewTranxMapper transLangNewTranxMapper;

    @Autowired
    private TransLangGoogleMapper transLangGoogleMapper;

    @Autowired
    private TransLangBaiDuMapper transLangBaiDuMapper;

    @Autowired
    private TransLangIflytekMapper transLangIflytekMapper;

    @Autowired
    private TransLangMicrosoftMapper transLangMicrosoftMapper;

    @Autowired
    private TransLangYouDaoMapper transLangYouDaoMapper;

    @Autowired
    private TransLangNiuMapper transLangNiuMapper;

    @Autowired
    private TransLangIbmMapper transLangIbmMapper;

    /**
     * 初始化语言
     * @param flag 是否强制更新
     */
    public void init(boolean flag) {
        initNiu(flag);
        initIflytek(flag);
        initNewTranx(flag);
        initGoogle(flag);
        initMicrosoft(flag);
        initBaiDu(flag);
        initYouDao(flag);
        initIbm(flag);

    }

    /**
     * 初始化百度语言支持缓存
     */
    private void initNiu(boolean flag) {
        List<TransLangNiu> list = transLangNiuMapper.selectList(null);
        ttInit(flag, list, TranslatorNameEnum.NIU);
    }

    /**
     * 初始化百度语言支持缓存
     */
    private void initIflytek(boolean flag) {
        List<TransLangIflytek> list = transLangIflytekMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.IFLYTEK);
        ttInit(flag, list, TranslatorNameEnum.IFLYTEK);
//        rasrInit(flag, list, TranslatorNameEnum.IFLYTEK);
    }

    /**
     * 初始化百度语言支持缓存
     */
    private void initBaiDu(boolean flag) {
        List<TransLangBaiDu> list = transLangBaiDuMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.BAIDU);
        ttInit(flag, list, TranslatorNameEnum.BAIDU);
        ttsInit(flag, list, TranslatorNameEnum.BAIDU);
    }


    /**
     * 初始化微软语言支持缓存
     */
    private void initMicrosoft(boolean flag) {
        List<TransLangMicrosoft> list = transLangMicrosoftMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.MICROSOFT);
        ttInit(flag, list, TranslatorNameEnum.MICROSOFT);
        ttsInit(flag, list, TranslatorNameEnum.MICROSOFT);
    }

    /**
     * 初始化谷歌语言支持缓存
     */
    private void initGoogle(boolean flag) {
        List<TransLangGoogle> list = transLangGoogleMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.GOOGLE);
        ttInit(flag, list, TranslatorNameEnum.GOOGLE);
        ttsInit(flag, list, TranslatorNameEnum.GOOGLE);
    }


    private void initIbm(boolean flag) {
        List<TransLangIbm> list = transLangIbmMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.IBM);
        ttInit(flag, list, TranslatorNameEnum.IBM);
        ttsInit(flag, list, TranslatorNameEnum.IBM);
    }

    /**
     * 初始化有道语言支持缓存
     */
    private void initYouDao(boolean flag) {
        List<TransLangYouDao> list = transLangYouDaoMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.YOUDAO);
        ttInit(flag, list, TranslatorNameEnum.YOUDAO);
        ttsInit(flag, list, TranslatorNameEnum.YOUDAO);
    }

    /**
     * 初始化xinyi语言支持缓存
     */
    private void initNewTranx(boolean flag) {
        List<TransLangNewTranx> list = transLangNewTranxMapper.selectList(null);
        asrInit(flag, list, TranslatorNameEnum.NEWTRANX);
        ttsInit(flag, list, TranslatorNameEnum.NEWTRANX);
        ttInit(flag, list, TranslatorNameEnum.NEWTRANX);
    }

    /**
     * @param flag       是否强制刷新
     * @param list       数据源
     * @param translator 语言支持方枚举
     */
    private void asrInit(boolean flag, List<? extends Serializable> list, TranslatorNameEnum translator) {
        log.info(">>>>>>>>>>>>>>>>>>>>{} ASR com.yunjivip.cloud.trans.ws.lang support is Loaded.<<<<<<<<<<<<<<<<<<<<", translator);
        String redisKey = RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.ASR, translator);
        //如果flag不为true则查看redis是否存在该缓存，如果有则不继续进行
        if (!flag) {
            Boolean hasKey = redisTemplate.hasKey(redisKey);
            if (null != hasKey && hasKey) return;
        }
        List<JSONObject> collect = list.parallelStream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
        //ASR语言支持缓存
        Map<String, TransLangSupportVO> langIdToAsrMap = collect.parallelStream()
                .filter(item -> StringUtils.isNotBlank(item.getString("asr")))
                .map(item -> TransLangSupportVO.builderAsr(
                        item.getInteger("langId"),
                        item.getString("langNameZh"),
                        item.getString("langNameEn"),
                        item.getString("asr"),
                        item.getString("dialect"),
                        item.getBoolean("asrEnabled"))
                )
                .collect(Collectors.toMap(item -> item.getLangId().toString(), mapper -> mapper));
        redisTemplate.delete(redisKey);
        redisTemplate.opsForHash().putAll(redisKey, langIdToAsrMap);
    }

    /**
     * @param flag       是否强制刷新
     * @param list       数据源
     * @param translator 语言支持方枚举
     */
    private void ttsInit(boolean flag, List<? extends Serializable> list, TranslatorNameEnum translator) {
        log.info(">>>>>>>>>>>>>>>>>>>>{} TTS com.yunjivip.cloud.trans.ws.lang support is Loaded.<<<<<<<<<<<<<<<<<<<<", translator);
        String redisKey = RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TTS, translator);
        if (!flag) {
            Boolean hasKey = redisTemplate.hasKey(redisKey);
            if (null != hasKey && hasKey) {
                return;
            }
        }
        List<JSONObject> collect = list.parallelStream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
        //TTS语言支持缓存
        Map<String, TransLangSupportVO> langIdToAsrMap = collect.parallelStream().filter(item -> StringUtils.isNotBlank(item.getString("tts")))
                .map(item -> TransLangSupportVO.builderTts(
                        item.getInteger("langId"),
                        item.getString("langNameZh"),
                        item.getString("langNameEn"),
                        item.getString("tts"),
                        item.getString("voiceName"),
                        item.getString("voiceNameMan"),
                        item.getInteger("gender"),
                        item.getBoolean("ttsEnabled"))
                ).collect(Collectors.toMap(item -> item.getLangId().toString(), mapper -> mapper));
        redisTemplate.delete(redisKey);
        redisTemplate.opsForHash().putAll(redisKey, langIdToAsrMap);
    }

    /**
     * @param flag       是否强制刷新
     * @param list       数据源
     * @param translator 语言支持方枚举
     */
    private void ttInit(boolean flag, List<? extends Serializable> list, TranslatorNameEnum translator) {
        log.info(">>>>>>>>>>>>>>>>>>>>{} TT com.yunjivip.cloud.trans.ws.lang support is Loaded.<<<<<<<<<<<<<<<<<<<<", translator);
        String redisKey = RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, translator);
        //如果flag不为true则查看redis是否存在该缓存，如果有则不继续进行
        if (!flag) {
            Boolean hasKey = redisTemplate.hasKey(redisKey);
            if (null != hasKey && hasKey) return;
        }
        List<JSONObject> collect = list.parallelStream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
        //TT语言支持缓存
        Map<String, TransLangSupportVO> langIdToAsrMap = collect.parallelStream()
                .filter(item -> StringUtils.isNotBlank(item.getString("tt")))
                .map(item -> TransLangSupportVO.builderTt(item.getInteger("langId"),
                        item.getString("langNameZh"),
                        item.getString("langNameEn"),
                        item.getString("tt"),
                        item.getBoolean("ttEnabled")))
                .collect(Collectors.toMap(item -> item.getLangId().toString(), mapper -> mapper));

        redisTemplate.delete(redisKey);
        redisTemplate.opsForHash().putAll(redisKey, langIdToAsrMap);
    }

    /**
     * @param flag       是否强制刷新
     * @param list       数据源
     * @param translator 语言支持方枚举
     */
//    private void rasrInit(boolean flag, List<? extends Serializable> list, TranslatorNameEnum translator) {
//        log.info(">>>>>>>>>>>>>>>>>>>>{} RASR com.yunjivip.cloud.trans.ws.lang support is Loaded.<<<<<<<<<<<<<<<<<<<<", translator);
//        String redisKey = RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.RASR, translator);
//        //如果flag不为true则查看redis是否存在该缓存，如果有则不继续进行
//        if (!flag) {
//            Boolean hasKey = redisTemplate.hasKey(redisKey);
//            if (null != hasKey && hasKey) return;
//        }
//        List<JSONObject> collect = list.parallelStream().map(item -> JSON.parseObject(JSON.toJSONString(item))).collect(Collectors.toList());
//        //TT语言支持缓存
//        Map<String, TransLangSupportVO> langIdToAsrMap = collect.parallelStream()
//                .filter(item -> StringUtils.isNotBlank(item.getString("rasr")))
//                .map(item -> TransLangSupportVO.builderRasr(item.getInteger("langId"),
//                        item.getString("langNameZh"),
//                        item.getString("langNameEn"),
//                        item.getString("rasr"),
//                        item.getBoolean("rasrEnabled"))
//                ).collect(Collectors.toMap(item -> item.getLangId().toString(), mapper -> mapper));
//
//        redisTemplate.delete(redisKey);
//        redisTemplate.opsForHash().putAll(redisKey, langIdToAsrMap);
//    }

}
