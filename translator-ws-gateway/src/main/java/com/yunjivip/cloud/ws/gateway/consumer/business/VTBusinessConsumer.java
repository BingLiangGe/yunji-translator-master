package com.yunjivip.cloud.ws.gateway.consumer.business;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.event.EventBus;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.ChineseDetectionUtil;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftCompatibles;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTRequest;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVTResultDto;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtsComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.config.NiuProperty;
import com.yunjivip.cloud.ws.gateway.event.model.SatsResponseEvent;
import com.yunjivip.cloud.ws.gateway.event.model.VtResponseEvent;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.SatsRequest;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import com.yunjivip.cloud.ws.gateway.model.response.VTResponse;
import com.yunjivip.cloud.ws.gateway.model.selector.SatsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.TtsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * vt 消费者
 *
 * @author: X-TAN
 * @date: 2021-05-11 11:01
 */
@Slf4j
@Component
public class VTBusinessConsumer implements BusinessConsumer {

    @Autowired
    private VTCache vtCache;
    @Autowired
    private MicrosoftServer microsoftServer;
    @Autowired
    private TtsComponent ttsComponent;
    @Autowired
    private ChannelSelectorService channelSelectorService;
    @Autowired
    private NiuProperty niuProperty;
    @Autowired
    private NiuTranslationService niuTranslationService;


    @Override
    public void consumer(MessageInfo messageInfo) {
        if (log.isDebugEnabled()) {
            log.debug("VtConsumer -> {}", JSON.toJSONString(messageInfo));
        }
        // 获取第三方返回结果
        MicrosoftVTResultDto result = (MicrosoftVTResultDto) messageInfo.getObjectData();
        if (ResponseStatus.DISCONNECT.equals(messageInfo.getResponseStatus()) || result == null) {
            return;
        }
//        // 只有一个字符返回，并且是标点符号，过滤掉
//        if (result.getText().length() == 1 && (DEFAULT_REGEX.matcher(result.getText()).find() || CHINESE_REGEX.matcher(result.getText()).find())) {
//            return;
//        }
        // 获取选择器
        VtChannelSelectorVO vo = vtCache.getChannelSelectVO(messageInfo.getSeq());
        Integer from = vo.getVtFrom().getLangId();
        Integer to = vo.getVtTo().getLangId();
        // 中英互译
        boolean translationBetweenChineseAndEnglish = ChineseDetectionUtil.isItChineseToEnglish(from, to)
                || ChineseDetectionUtil.isItEnglishToChinese(from, to)
                || ChineseDetectionUtil.isEnglishOrChineseEqual(from, to);
        // 微软中英互译，进行兼容性处理
        if (TranslatorNameEnum.MICROSOFT.name().equals(messageInfo.getChannelCode()) && translationBetweenChineseAndEnglish) {
            translationBetweenChineseAndEnglishHandler(messageInfo, result, vo);
            return;
        }
        // 科大中英互译
        if (TranslatorNameEnum.IFLYTEK.name().equals(messageInfo.getChannelCode())) {
            translationBetweenChineseAndEnglishHandler(messageInfo, result, vo);
            return;
        }
        sessionSend(messageInfo, result, vo);
    }

    /**
     * 标点符号
     */
    static Pattern DEFAULT_REGEX = Pattern.compile("[!-/:-@\\[-`{-~]");


    /**
     * 定义包含中文标点符号的正则表达式
     */
    static Pattern CHINESE_REGEX = Pattern.compile("[\u3000-\u303F\uFF00-\uFFEF]");
    ;

    /**
     * 推送翻译结果
     *
     * @param messageInfo
     */
    private void sessionSend(MessageInfo messageInfo, MicrosoftVTResultDto result, VtChannelSelectorVO vo) {
        try {
            String seq = messageInfo.getSeq();
            Session session = vtCache.getSession(seq);
            if (ObjectUtils.isEmpty(session)) {
                log.error("未找到对应的客户端推送管道, sid:{},消息：{} ", seq, JSON.toJSONString(messageInfo));
                return;
            }
            if (ObjectUtils.isNotEmpty(messageInfo.getResponseStatus()) && messageInfo.getResponseStatus() == ResponseStatus.DISCONNECT) {
                VTResponse vtResponse = vtCache.getResponse(seq);
                session.sendText(vtResponse.fail(ResponseStatus.DISCONNECT).toJSONString());
            } else {
                VTResponse vtResponse = vtCache.getResponse(seq);
                if (!messageInfo.isSuccess() || (messageInfo.getObjectData() == null && messageInfo.getData() == null)) {
                    log.error("VT业务消费者,翻译失败重新容错处理，当前翻译sid:{} 翻译通道：{},vtResponse:{}", seq, messageInfo.getChannelCode(), vtResponse);
                    session.sendText(vtResponse.fail(ResponseStatus.NOT_FOUND).toJSONString());
                    return;
                }
                // 有识别无翻译的情况处理
                if (StrUtil.isNotBlank(result.getText()) && result.getTranlText() == null) {
                    Map<Integer, String> langMap = new HashMap<>();
                    langMap.put(vo.getVtFrom().getLangId(), vo.getVtFrom().getLanguageCode());
                    langMap.put(vo.getTtTo().getLangId(), vo.getTtTo().getLanguageCode());
                    // 发起语言检测
                    Integer[] languages = MicrosoftCompatibles.autoDetectSourceLanguage(seq, result.getText(),
                            result.getSourceLangId(), vo.getVtFrom().getLangId(), vo.getTtTo().getLangId());
                    Integer detectFrom = languages[0];
                    // 检测语言和目标语言一样，进行反转语言
                    Integer detectTo = Objects.equals(detectFrom, languages[1]) ? vo.getVtFrom().getLangId() : languages[1];

                    String fromLangCode = langMap.get(detectFrom);
                    String toLangCode = langMap.get(detectTo);
                    log.warn("VT有识别无翻译的情况处理, seq: {}, fromLangCode: {}, toLangCode: {}, text: {}", seq, fromLangCode, toLangCode, result.getText());
                    String resText = microsoftServer.textToText(MicrosoftTTRequest.builder()
                            .text(result.getText())
                            .sourcesLanguageCode(fromLangCode)
                            .targetLanguageCode(toLangCode)
                            .build());
                    result.setTranlText(resText);
                    result.setSourceLangId(detectFrom);
                    result.setTranslationLangId(detectTo);
                }
                vtResponse.setData(result.getText());
                vtResponse.setTransData(result.getTranlText());
                vtResponse.setSid(messageInfo.getSid());
                session.sendText(vtResponse.success(result, messageInfo.isLast()).toJSONString());
                EventBus.publish(new VtResponseEvent(vtResponse));

//                VTRequest request = vtCache.getRequestBySeq(seq);
//                if (Objects.equals(request.getTtsEnable(), 1)) {
//                    TtsChannelSelectorVO ttsVo = vo.getTts();
//                    // 判断目标语言是否发生变更，有变更重新选举tts语言支持
//                    if (!Objects.equals(request.getTo(), result.getTranslationLangId())) {
//                        ttsVo = channelSelectorService.ttsChannelSelector(result.getTranslationLangId(), request.getTtsFormat(), seq, session);
//                    }
//                    // 发起TTS
//                    ttsComponent.textToVoice(WsApiCodeEnum.VT, ttsVo, seq, result.getTranlText(), request.getSound());
//                }
            }
        } catch (Exception e) {
            log.error("VT业务消费者异常:{}", JSON.toJSONString(messageInfo), e);
        }
    }

    /**
     * 中英结果特殊处理
     *
     * @param messageInfo
     */
    private void translationBetweenChineseAndEnglishHandler(MessageInfo messageInfo, MicrosoftVTResultDto result, VtChannelSelectorVO vo) {
        try {
            Integer from = vo.getVtFrom().getLangId();
            Integer to = vo.getVtTo().getLangId();
            // 科大处理
            if (TranslatorNameEnum.IFLYTEK.name().equals(messageInfo.getChannelCode())) {
                if (messageInfo.getLangId().equals(messageInfo.getTargetLangId())) {
                    sessionSend(messageInfo, result, vo);
                    return;
                }
                // 中到英，并且原文是中文，直接推送
                boolean a = ChineseDetectionUtil.isItChineseToEnglish(from, to) && from.equals(messageInfo.getLangId());
                // 英到中，并且原文是中文，直接推送
                boolean b = ChineseDetectionUtil.isItEnglishToChinese(from, to) && to.equals(messageInfo.getLangId());
                if (a || b) {
                    sessionSend(messageInfo, result, vo);
                    return;
                }
            }
            // 微软处理
            if (TranslatorNameEnum.MICROSOFT.name().equals(messageInfo.getChannelCode())) {
                // 目标是英语，并且文字不包含中文（直接推送）
                if (ChineseDetectionUtil.isEnglish(result.getTranslationLangId()) && 1 != ChineseDetectionUtil.isChinese(result.getTranlText())) {
                    sessionSend(messageInfo, result, vo);
                    return;
                }
                // 目标是中文，并且文字不包含英文 （直接推送）
                if (ChineseDetectionUtil.isChinese(result.getTranslationLangId()) && -1 != ChineseDetectionUtil.isChinese(result.getTranlText())) {
                    sessionSend(messageInfo, result, vo);
                    return;
                }
            }
            // 否则翻转结果，翻译后推送
            flipBack(messageInfo, result, vo);
        } catch (Exception e) {
            log.error("VT业务消费者异常", e);
        }
    }

    /**
     * 翻转并翻译结果
     */
    private void flipBack(MessageInfo messageInfo, MicrosoftVTResultDto result, VtChannelSelectorVO vo) {
        TransLangSupportVO from = Optional.of(vo.getTtFrom())
                .filter(it -> result.getSourceLangId().equals(it.getLangId()))
                .orElse(vo.getTtTo());
        TransLangSupportVO to = Optional.of(vo.getTtTo())
                .filter(it -> result.getTranslationLangId().equals(it.getLangId()))
                .orElse(vo.getTtFrom());
        // 获取翻译译文
        String resText = microsoftServer.textToText(MicrosoftTTRequest.builder()
                .text(result.getText())
                .sourcesLanguageCode(from.getLanguageCode())
                .targetLanguageCode(to.getLanguageCode())
                .build());
//        ProviderTtResponse response = niuTranslationService.translation(NiuTtRequest.builder(
//                from.getLanguageCode(), to.getLanguageCode(), niuProperty.getHost(), niuProperty.getApiKey()), microsoftVtResultDto.getText()
//        );
        result.setTranlText(resText);
        result.setSid(null);
        messageInfo.setTransData(resText);
        // 返回结果替换
        messageInfo.setObjectData(result);
        sessionSend(messageInfo, result, vo);
    }
}
