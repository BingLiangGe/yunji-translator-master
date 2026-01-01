package com.yunjivip.cloud.api.lang;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.lang.cache.TransChannelCache;
import com.yunjivip.cloud.api.lang.cache.TransChannelLangSupportCache;
import com.yunjivip.cloud.api.lang.cache.TransChannelWeightCache;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 通道选择器
 *
 * @author: X-TAN
 * @date: 2021-05-12 10:19
 */
@Slf4j
@Service
public class ChannelSelectorElection {

    @Autowired
    private TransChannelCache transChannelCache;

    @Autowired
    private TransChannelWeightCache transChannelWeightCache;

    @Autowired
    private TransChannelLangSupportCache transChannelLangSupportCache;

    /**
     * 翻译选举
     * @param mode        翻译类型
     * @param from        源语种id
     * @param to          目标语种id
     * @param audioFormat 翻译类型为ASR/TTS 时需要传入文件类型
     * @return
     */
    protected TranslatorNameEnum election(TranslationModeEnum mode, Integer from, Integer to, String audioFormat) {
        List<TranslatorNameEnum> channelWeightList = transChannelWeightCache.getChannelWeightList(mode);
        if (channelWeightList.isEmpty()) throw new InnerException("权重列表非法，请检查服务源配置是否存在问题。");
        log.info("【{}】开始选举 -> 源语种id：{}，目标语种id：{}, audioFormat：{}, 目前正在运行的权重列表：{}", mode, from, to, audioFormat, JSON.toJSONString(channelWeightList));
        //录音转写去除长链接第三方
        channelWeightList.remove(TranslatorNameEnum.IFLYTEK);
        channelWeightList.remove(TranslatorNameEnum.GOOGLE);
        channelWeightList.remove(TranslatorNameEnum.MICROSOFT);
        channelWeightList.remove(TranslatorNameEnum.YOUDAO);
        //是否存在语种默认指定通道
        //TODO
        //按照渠道权重排行榜的顺序进行匹配
        //如果无默认的翻译服务提供者，则根据权重列表依次扫描具备条件的翻译服务提供者
        List<TranslatorNameEnum> collect = channelWeightList.stream()
                .filter(translator -> languageFilter(translator, mode, from, to))
                .collect(Collectors.toList());

        if (collect.isEmpty()) {
            if (TranslationModeEnum.TT.equals(mode)) {
                log.info("不支持该语种的[{}]。源语言id:{}，目标语言id:{}", mode, from, to);
                throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
            } else {
                log.info("不支持该语种的[{}]。语言id:{}", mode, from);
                throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
            }
        }
        //校验格式是否支持格式
        TranslatorNameEnum translatorNameEnum = collect.stream()
                .filter(item -> {
                    if (mode == TranslationModeEnum.TT) return true;
                    return transChannelCache.getFormats(item, mode).contains(audioFormat.toLowerCase());
                })
                .findFirst()
                .orElseThrow(() -> {
                    log.info("不支持该格式的[{}]。传入的格式为:{}", mode, audioFormat);
                    return new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
                });
        return translatorNameEnum;
    }


    /**
     * 过滤
     * 是否拥有翻译对应源语种与目标语种的能力
     *
     * @param translator 翻译服务提供者
     * @param mode       翻译类型
     * @param from       源语种id
     * @param to         目标语种id
     * @return
     */
    private boolean languageFilter(TranslatorNameEnum translator, TranslationModeEnum mode, Integer from, Integer to) {
        TransLangSupportVO sourceTransLangSupportVO = transChannelLangSupportCache.getTransLangSupportVo(translator, mode, from);
        switch (mode) {
            case ASR:
                return sourceTransLangSupportVO != null && sourceTransLangSupportVO.getAsrEnabled();
            case TT:
                //如果是TT模式需要查询一下目标语言与翻译服务是否支持
                TransLangSupportVO targetTransLangSupportVO = transChannelLangSupportCache.getTransLangSupportVo(translator, mode, to);
                return sourceTransLangSupportVO != null &&
                        targetTransLangSupportVO != null &&
                        sourceTransLangSupportVO.getTtEnabled() &&
                        targetTransLangSupportVO.getTtEnabled();
            case TTS:
                return sourceTransLangSupportVO != null && sourceTransLangSupportVO.getTtsEnabled();
            default:
                return false;
        }
    }
}
