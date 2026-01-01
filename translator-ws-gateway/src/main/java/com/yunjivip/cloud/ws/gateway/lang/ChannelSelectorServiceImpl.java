package com.yunjivip.cloud.ws.gateway.lang;

import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.lang.cache.TransChannelLangSupportCache;
import com.yunjivip.cloud.ws.gateway.model.selector.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 语言选择器实现类
 */
@Slf4j
@Service
public class ChannelSelectorServiceImpl implements ChannelSelectorService {

    @Autowired
    private ChannelSelectorElection channelSelectorElection;
    @Autowired
    private TransChannelLangSupportCache transChannelLangSupportCache;

    /**
     * @Author face
     * @Description 语音识别选择器
     * @Date 2021/11/8
     **/
    @Override
    public AsrChannelSelectorVO asrChannelSelector(String seq, Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, Session session) {
        AsrChannelSelectorVO vo = new AsrChannelSelectorVO();
        TranslatorNameEnum translator = TranslatorNameEnum.MICROSOFT;
//       channelSelectorElection.getConfigChannel(session.getTag(), from, null, TranslationModeEnum.ASR);
//        if (translator == null) {
//        translator = channelSelectorElection.election(TranslationModeEnum.ASR, from, null, asrFormat);
//        }
        TransLangSupportVO fromLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.ASR, from);
        if (Objects.isNull(fromLangSupport)) {
            log.error("ASR翻译渠道选举失败,seq{},from:{}", seq, from);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        if (to != null && to != -1) {
            TransLangSupportVO toLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.ASR, to);
            if (Objects.isNull(toLangSupport)) {
                log.error("ASR翻译渠道选举失败,seq{},to:{}", seq, to);
                throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
            }
            vo.setTo(toLangSupport);
        } else {
            vo.setTo(fromLangSupport);
        }
        log.info("ASR语音识别选择器,路由渠道,tag:{},seq:{},translator:{},from:{},to:{},asrFormat:{}", session.getTag(), seq, translator, from,to, asrFormat);
        vo.setTranslator(translator);
        vo.setFrom(fromLangSupport);
        vo.setAuto(auto);
        vo.setFlow(flow);
        vo.setDetectMode(detectMode);
        vo.setFormat(AudioFormatEnum.getEnum(asrFormat));
        vo.setExtraParams(extraParams);
        return vo;
    }

    /**
     * @Author face
     * @Description 文本翻译选择器
     * @Date 2021/11/8
     **/
    @Override
    public TtChannelSelectorVO ttChannelSelector(String seq, Integer from, Integer to, Session session) {
        TranslatorNameEnum translator = channelSelectorElection.election(TranslationModeEnum.TT, from, to, null);
        //channelSelectorElection.getConfigChannel(session.getTag(), from, to, TranslationModeEnum.TT);
        TransLangSupportVO formLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, from);
        if (Objects.isNull(formLangSupport)) {
            log.error("TT翻译渠道选举失败,seq{},from:{}", seq, from);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        TransLangSupportVO toLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, to);
        if (Objects.isNull(toLangSupport)) {
            log.error("TT翻译渠道选举失败,seq{},to:{}", seq, to);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        log.info("TT文本翻译选择器,路由渠道,tag:{},seq:{},translator:{},from:{},to:{}", session.getTag(), seq, translator, from, to);
        TtChannelSelectorVO channelSelectorVO = new TtChannelSelectorVO();
        channelSelectorVO.setTranslator(translator);
        channelSelectorVO.setFrom(formLangSupport);
        channelSelectorVO.setTo(toLangSupport);
        return channelSelectorVO;
    }

    /**
     * @Author face
     * @Description VT翻译选择器
     * @Date 2021/11/8
     **/
    @Override
    public VtChannelSelectorVO vtChannelSelector(Integer from, Integer to, String tag, String seq, String voiceFormat, String ttsFormat, AsrExtraParams extraParams, Session session) {
        TranslatorNameEnum translator = TranslatorNameEnum.MICROSOFT;
        VtChannelSelectorVO channelSelectorVO = new VtChannelSelectorVO();
        TransLangSupportVO vtFormLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TTS, from);
        if (Objects.isNull(vtFormLangSupport)) {
            log.error("VT翻译渠道选举失败,seq{},from:{}", seq, from);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        TransLangSupportVO vtToLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TTS, to);
        if (Objects.isNull(vtToLangSupport)) {
            log.error("VT翻译渠道选举失败,seq{},to:{}", seq, to);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        TransLangSupportVO ttFormLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, from);
        if (Objects.isNull(ttFormLangSupport)) {
            log.error("VT-TT翻译渠道选举失败,seq{},from:{}", seq, from);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        TransLangSupportVO ttToLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TT, to);
        if (Objects.isNull(ttToLangSupport)) {
            log.error("VT-TT翻译渠道选举失败,seq{},to:{}", seq, to);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        channelSelectorVO.setTranslator(translator);
        channelSelectorVO.setVtFrom(vtFormLangSupport);
        channelSelectorVO.setVtTo(vtToLangSupport);
        channelSelectorVO.setTtFrom(ttFormLangSupport);
        channelSelectorVO.setTtTo(ttToLangSupport);
        channelSelectorVO.setVoiceFormat(AudioFormatEnum.getEnum(voiceFormat));
        channelSelectorVO.setTts(this.ttsChannelSelector(to, ttsFormat, seq, session));
        channelSelectorVO.setExtraParams(extraParams);
        log.info("VT语音识别选择器,路由渠道,tag:{},translator:{},from:{},to:{},from:{},to:{}", tag, translator, from, to, channelSelectorVO.getVtFrom().getLanguageCode(), channelSelectorVO.getVtTo().getLanguageCode());
        return channelSelectorVO;
    }


    /**
     * @Author face
     * @Description 语音合成选择器
     * @Date 2021/11/8
     **/
    @Override
    public TtsChannelSelectorVO ttsChannelSelector(Integer to, String ttsFormat, String seq, Session session) {
        TtsChannelSelectorVO vo = new TtsChannelSelectorVO();
        TranslatorNameEnum translator = TranslatorNameEnum.MICROSOFT;
//        channelSelectorElection.getConfigChannel(session.getTag(), to, null, TranslationModeEnum.TTS);
//        if (translator == null) {
//            translator = channelSelectorElection.election(TranslationModeEnum.TTS, to, null, ttsFormat);
//        }
        TransLangSupportVO toLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.TTS, to);
        if (Objects.isNull(toLangSupport)) {
            log.error("TTS翻译渠道选举失败,seq{},to:{}", seq, to);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        log.info("TTS语音合成选择器,路由渠道,tag:{},seq:{},translator:{},to:{},ttsFormat:{}", session.getTag(), seq, translator, to, ttsFormat);
        vo.setTranslator(translator);
        vo.setTo(toLangSupport);
        vo.setFormat(AudioFormatEnum.getEnum(ttsFormat));
        vo.setSeq(seq);
        return vo;
    }

    @Override
    public AtChannelSelectorVO atChannelSelector(String seq, Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, Session session) {
        AtChannelSelectorVO vo = new AtChannelSelectorVO();
        vo.setAsr(this.asrChannelSelector(seq, from, to, auto, flow, detectMode, asrFormat, extraParams, session));
        vo.setTt(this.ttChannelSelector(seq, from, to, session));
        return vo;
    }

    @Override
    public AtsChannelSelectorVO atsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session) {
        AtsChannelSelectorVO vo = new AtsChannelSelectorVO();
        vo.setAsr(this.asrChannelSelector(seq, from, to, auto, flow, detectMode, asrFormat, extraParams, session));
        vo.setTt(this.ttChannelSelector(seq, from, to, session));
        vo.setTts(this.ttsChannelSelector(to, ttsFormat, seq, session));
        return vo;
    }

    @Override
    public MatsChannelSelectorVO matsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session) {
        MatsChannelSelectorVO vo = new MatsChannelSelectorVO();
        vo.setAsr(this.asrChannelSelector(seq, from, to, auto, flow, detectMode, asrFormat, extraParams, session));
        vo.setTt(this.ttChannelSelector(seq, from, to, session));
        vo.setTts(this.ttsChannelSelector(to, ttsFormat, seq, session));
        return vo;
    }

    @Override
    public SatsChannelSelectorVO satsChannelSelector(Integer from, Integer to, Integer auto, Integer flow, Integer detectMode, String asrFormat, AsrExtraParams extraParams, String ttsFormat, String seq, Session session) {
        SatsChannelSelectorVO vo = new SatsChannelSelectorVO();
        vo.setAsr(this.asrChannelSelector(seq, from, to, auto, flow, detectMode, asrFormat, extraParams, session));
        vo.setTt(this.ttChannelSelector(seq, from, to, session));
        vo.setTts(this.ttsChannelSelector(to, ttsFormat, seq, session));
        return vo;
    }

    @Override
    public TsChannelSelectorVO tsChannelSelector(Integer from, Integer to, String ttsFormat, String seq, Session session) {
        TsChannelSelectorVO vo = new TsChannelSelectorVO();
        vo.setTt(this.ttChannelSelector(seq, from, to, session));
        vo.setTts(this.ttsChannelSelector(to, ttsFormat, seq, session));
        return vo;
    }

    @Override
    public CtChannelSelectorVO ctChannelSelector(Integer from, String asrFormat, AsrExtraParams extraParams, String seq, Session session) {
        TranslatorNameEnum translator = TranslatorNameEnum.MICROSOFT;
        List<TransLangSupportVO> langSupports = transChannelLangSupportCache.loadAllLangSupports(translator, TranslationModeEnum.ASR);
        TransLangSupportVO fromLangSupport = transChannelLangSupportCache.getTransLangSupportVo(translator, TranslationModeEnum.ASR, from);
        if (Objects.isNull(fromLangSupport)) {
            log.error("ASR翻译渠道选举失败,seq{},from:{}", seq, from);
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        Map<Integer, String> langMap = langSupports.stream().collect(Collectors.toMap(TransLangSupportVO::getLangId, TransLangSupportVO::getLanguageCode));
        CtChannelSelectorVO vo = new CtChannelSelectorVO();
        vo.setTranslator(translator);
        vo.setFrom(fromLangSupport);
        vo.setFormat(AudioFormatEnum.getEnum(asrFormat));
        vo.setExtraParams(extraParams);
        vo.setLangMap(langMap);
        return vo;
    }
}

