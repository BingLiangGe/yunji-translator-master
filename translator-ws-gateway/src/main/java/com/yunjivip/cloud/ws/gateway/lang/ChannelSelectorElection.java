package com.yunjivip.cloud.ws.gateway.lang;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.dubbo.service.trans.TransRegionConfigDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransRegionConfigVO;
import com.yunjivip.cloud.ws.gateway.lang.cache.TransChannelLangSupportCache;
import com.yunjivip.cloud.ws.gateway.lang.cache.TransChannelWeightCache;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 通道选择器
 */
@Slf4j
@Service
public class ChannelSelectorElection {

    @Autowired
    private TransChannelWeightCache transChannelWeightCache;
    @Autowired
    private TransChannelLangSupportCache transChannelLangSupportCache;
    @DubboReference
    private TransRegionConfigDubboService transRegionConfigDubboService;

    /**
     * 翻译渠道选举
     */
    protected TranslatorNameEnum election(TranslationModeEnum mode, Integer from, Integer to, String audioFormat) {
        List<TranslatorNameEnum> weightList = transChannelWeightCache.getChannelWeightList(mode);
        if (CollectionUtils.isEmpty(weightList)) {
            log.error("翻译渠道选举失败,权重列表为空,mode:{},from:{},to:{},audioFormat:{}", mode, from, to, audioFormat);
            throw new InnerException("翻译渠道选举," + mode + "权重列表为空，请检查服务源配置.");
        }

        log.info("翻译渠道选举开始,mode:{},from:{},to:{},audioFormat:{},channelWeightList:{}", mode, from, to, audioFormat, JSON.toJSONString(weightList));
        List<TranslatorNameEnum> filterWeightList = weightList.stream().filter(translator -> languageFilter(translator, mode, from, to)).collect(Collectors.toList());
        if (filterWeightList.isEmpty()) {
            log.error("翻译渠道选举失败,过滤失败,mode{},from:{},to:{}", mode, from, to);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        return filterWeightList.get(0);
    }


    /**
     * 获取通道语言路由配置
     */
    public TranslatorNameEnum getConfigChannel(String tag, Integer from, Integer to, TranslationModeEnum mode) {
        List<TransRegionConfigVO> configVOS = transRegionConfigDubboService.selectConfigByTag(tag);
        if (CollectionUtils.isEmpty(configVOS)) {
            TransRegionConfigVO transRegionConfigVO = transRegionConfigDubboService.selectConfigByLang(from, to, mode.name());
            if (!ObjectUtils.isEmpty(transRegionConfigVO) && transRegionConfigVO.isEnable()) {
                return transRegionConfigVO.getChannelCode();
            } else {
                return null;
            }
        }

        TranslatorNameEnum second = null;
        for (TransRegionConfigVO configVO : configVOS) {
            if (!configVO.isEnable() || !mode.equals(configVO.getTransType())) {
                continue;
            }
            switch (Objects.requireNonNull(mode)) {
                case TT:
                    if (from.intValue() == configVO.getFromId() && to.intValue() == configVO.getToId()) {
                        return configVO.getChannelCode();
                    } else {
                        second = configVO.getChannelCode();
                    }
                    break;
                case ASR:
                case TTS:
                    if (from.intValue() == configVO.getFromId()) {
                        return configVO.getChannelCode();
                    } else {
                        second = configVO.getChannelCode();
                    }
                    break;
                default:
                    break;
            }
        }
        return second;
    }

    /**
     * 过滤选举翻译渠道
     */
    private boolean languageFilter(TranslatorNameEnum translator, TranslationModeEnum modeEnum, Integer from, Integer to) {
        TransLangSupportVO langSupportVO = transChannelLangSupportCache.getTransLangSupportVo(translator, modeEnum, from);
        if (langSupportVO == null) {
            return Boolean.FALSE;
        }
        switch (modeEnum) {
            case ASR:
                return langSupportVO.getAsrEnabled();
            case TTS:
                return langSupportVO.getTtsEnabled();
            case TT:
                TransLangSupportVO toLangSupportVO = transChannelLangSupportCache.getTransLangSupportVo(translator, modeEnum, to);
                return toLangSupportVO != null && langSupportVO.getTtEnabled() && toLangSupportVO.getTtEnabled();
            default:
                return false;
        }
    }
}
