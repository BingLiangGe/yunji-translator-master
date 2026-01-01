package com.yunjivip.cloud.api.lang;


import com.yunjivip.cloud.api.lang.cache.TransChannelLangSupportCache;
import com.yunjivip.cloud.api.outreach.model.AsyncChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtsChannelSelectorVO;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * 语言选择器实现类
 *
 * @author: X-TAN
 * @date: 2021-05-12 09:17
 */
@Service
public class ChannelSelectorServiceImpl implements ChannelSelectorService {

    @Autowired
    private TransChannelLangSupportCache transChannelLangSupportCache;

    @Autowired
    private ChannelSelectorElection channelSelectorElection;

    @Override
    public TtChannelSelectorVO ttChannelSelector(Integer from, Integer to) {
        TtChannelSelectorVO vo = new TtChannelSelectorVO();
        TranslatorNameEnum translator = channelSelectorElection.election(TranslationModeEnum.TT, from, to, null);
        vo.setTranslator(translator);
        vo.setFrom(transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, from));
        vo.setTo(transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, to));
        return vo;
    }

    @Override
    public TtsChannelSelectorVO ttsChannelSelector(Integer to, String ttsFormat) {
        TtsChannelSelectorVO vo = new TtsChannelSelectorVO();
        TranslatorNameEnum translator = TranslatorNameEnum.MICROSOFT;
        TransLangSupportVO toLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TTS, to);
        if (Objects.isNull(toLangSupport)) {
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        vo.setTranslator(translator);
        vo.setTo(toLangSupport);
        vo.setFormat(AudioFormatEnum.getEnum(ttsFormat));
        return vo;
    }

    @Override
    public AsyncChannelSelectorVO asrChannelSelector(Integer from, String asrFormat) {
        AsyncChannelSelectorVO vo = new AsyncChannelSelectorVO();
        TranslatorNameEnum translator = channelSelectorElection.election(TranslationModeEnum.ASR, from, null, asrFormat);
        vo.setTranslator(translator);
        vo.setFrom(transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.ASR, from));
        vo.setFormat(AudioFormatEnum.getEnum(asrFormat));
        return vo;
    }

}
