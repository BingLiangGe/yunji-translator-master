package com.yunjivip.cloud.api.controller;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.async.BatchTranslationTask;
import com.yunjivip.cloud.api.business.ApiPrivilegeChecker;
import com.yunjivip.cloud.api.components.TtRecordComponent;
import com.yunjivip.cloud.api.dto.AsyncTranslationBatchDTO;
import com.yunjivip.cloud.api.dto.TranslationBatchDTO;
import com.yunjivip.cloud.api.dto.TranslationDTO;
import com.yunjivip.cloud.api.lang.ChannelSelectorService;
import com.yunjivip.cloud.api.message.ApiUsageCollectionMq;
import com.yunjivip.cloud.api.message.model.TranslatorUsageCollectionMessage;
import com.yunjivip.cloud.api.outreach.model.TtRequest;
import com.yunjivip.cloud.api.outreach.model.TtsRequest;
import com.yunjivip.cloud.api.property.NiuProperty;
import com.yunjivip.cloud.api.record.TtComponent;
import com.yunjivip.cloud.api.record.TtsComponent;
import com.yunjivip.cloud.api.vo.TranslationBatchTaskVO;
import com.yunjivip.cloud.api.vo.TranslationBatchVO;
import com.yunjivip.cloud.api.vo.TranslationVO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.record.TtRecordVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtBatchResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.dom4j.DocumentException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.net.SocketTimeoutException;
import java.util.Collections;

/**
 * 文本翻译控制器
 *
 * @author: X-TAN
 * @date: 2021-06-08 17:20
 */
@Slf4j
@RestController
@RequestMapping("/translation")
public class TranslationController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private NiuTranslationService niuTranslationService;

    @Autowired
    private NiuProperty niuProperty;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @Autowired
    private TtRecordComponent ttRecordComponent;

    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private TtsComponent ttsComponent;

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @Autowired
    private BatchTranslationTask batchTranslationTask;

    @Autowired
    private ApiUsageCollectionMq apiUsageCollectionMq;

    @Autowired
    private ApiPrivilegeChecker apiPrivilegeChecker;

    /**
     * 单句翻译
     */
    @PostMapping("/single")
    public Mono<Response<TranslationVO>> translation(@Validated @RequestBody Mono<TranslationDTO> mono, @ApiAuth ApiAuthEntity auth) {
        log.info("单句翻译请求mono:{}", mono);
        return mono.map(it -> {
            String sid = SnowFlake.nextStrId();
            TtRequest request=new TtRequest();
            request.setFrom(it.getFrom());
            request.setTo(it.getTo());
            request.setText(it.getText());
            request.setSid(sid);
            // 检测功能是否可用
//            if (!apiPrivilegeChecker.checkApi(auth.getTag(), WsApiCodeEnum.TT.name())) {
//                return Response.fail(ResponseStatus.PRIVILEGES_UNAVAILABLE);
//            }
            try {
                String translationText = ttComponent.translation(WsApiCodeEnum.TT, request, sid, it.getText(), auth);
                log.info("单句翻译结果mono:{},text:{}", mono, translationText);
                if (StringUtils.isBlank(translationText)) {
                    return Response.fail(ResponseStatus.TT_NOT_FOUND);
                }
                if (!it.isTtsEnable()) {
                    return Response.ok(TranslationVO.builder(sid, translationText));
                }
                TtsRequest ttsRequest = TtsRequest.builder().sid(sid).to(request.getTo()).text(translationText)
                        .ttsFormat(it.getTtsFormat()).sound(it.getSound()).build();
                String ttsUrl = ttsComponent.translation(WsApiCodeEnum.TT, ttsRequest, auth);
                log.info("单句翻译结果, ttsUrl: {}", ttsUrl);
                if (StringUtils.isBlank(ttsUrl)) {
                    return Response.fail(ResponseStatus.TTS_NOT_FOUND);
                }
                return Response.ok(TranslationVO.builder(sid, translationText, ttsUrl));
            } catch (Exception e) {
                log.info("单句翻译,翻译异常:{}", mono, e);
                return Response.fail(ResponseStatus.TT_NOT_FOUND);
            }
        });
    }


    /**
     * 批量翻译
     */
    @PostMapping("/batch")
    public Mono<Response<TranslationBatchVO>> translationBatch(@Validated @RequestBody Mono<TranslationBatchDTO> mono, @ApiAuth ApiAuthEntity auth) {
        return mono.map(it -> {
            long startTime = System.currentTimeMillis();
            String sid = SnowFlake.nextStrId();
            String join = JSON.toJSONString(it.getTexts());
            String businessType = it.getBusinessType();
            // 检测功能是否可用
            if (!apiPrivilegeChecker.checkApi(auth.getTag(), businessType)) {
                return Response.fail(ResponseStatus.PRIVILEGES_UNAVAILABLE);
            }
            try {
                TransLangSupportVO to = getLang(it.getTo());
                if (null == to) {
                    return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND, String.format("to:%d该语言无可用的翻译模型！", it.getTo()));
                }
                TransLangSupportVO from = getLang(it.getFrom());
                if (null == from) {
                    return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND, String.format("from:%d该语言无可用的翻译模型！", it.getFrom()));
                }
                TtDictionaryDubboPO dictionary = ttDictionaryDubboService.findById(it.getFrom(), it.getTo(), join);
                boolean success;
                ProviderTtBatchResponse translation = new ProviderTtBatchResponse();
                if (null != dictionary) {
                    ttRecordComponent.saveRecordAndRemoveCache(sid, auth, join, dictionary.getResult(), dictionary.getFrom(), dictionary.getTo(), 0, false, true, "API", dictionary.getChannelCode());
                    success = true;
                } else {
                    translation = niuTranslationService.translationBatch(NiuTtRequest.builder(from.getLanguageCode(), to.getLanguageCode(), niuProperty.getHost(), niuProperty.getApiKey()), it.getTexts());
                    ttRecordComponent.saveRecordAndRemoveCache(sid, auth, join, translation.isSuccess() ? JSON.toJSONString(translation.getTexts()) : translation.getMsg(), it.getFrom(), it.getTo(), System.currentTimeMillis() - startTime, translation.isSuccess(), true, "API", TranslatorNameEnum.NIU.name());
                    success = translation.isSuccess();
                }
                if (success) {
                    TranslationBatchVO batchVO;
                    if (null != dictionary) {
                        batchVO = TranslationBatchVO.builder(sid, JSON.parseArray(dictionary.getResult(), String.class));
                    } else {
                        batchVO = TranslationBatchVO.builder(sid, translation.getTexts());
                    }
                    // api用例采集
                    apiUsageCollectionMq.send(TranslatorUsageCollectionMessage.builder()
                                    .type(TranslatorUsageCollectionMessage.TranslatorFeeDeductionType.BATCH)
                                    .businessType(businessType)
                                    .sid(sid)
                                    .channel(TranslatorNameEnum.NIU.name())
                                    .from(it.getFrom()).to(it.getTo())
                                    .appId(auth.getAppId())
                                    .deviceTag(auth.getTag())
                                    .value(ObjectUtil.defaultIfNull(batchVO.getTexts(), Collections.<String>emptyList())
                                            .stream().mapToLong(String::length).reduce(0L, Long::sum))
                            .build());
                    return Response.ok(batchVO);
                }
                return Response.fail(ResponseStatus.TT_NOT_FOUND);
            } catch (DocumentException e) {
                log.info("批量翻译,解析xml异常:{}", mono, e);
            } catch (SocketTimeoutException e) {
                log.info("批量翻译,翻译超时:{}", mono, e);
            } catch(Exception e) {
                log.info("批量翻译,翻译异常:{}", mono, e);
            }
            return Response.fail(ResponseStatus.TT_NOT_FOUND);
        });
    }

    /**
     * 异步批量翻译
     * @param mono
     * @param auth
     * @return
     */
    @PostMapping("/async/batch")
    public Mono<Response> asyncTranslationBatch(@Validated @RequestBody Mono<AsyncTranslationBatchDTO> mono, @ApiAuth ApiAuthEntity auth){
        return mono.map(it -> {
            //获取语言支持
            TransLangSupportVO to = getLang(it.getTo());
            if (null == to)
                return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND, String.format("to:%d该语言无可用的翻译模型！", it.getTo()));
            TransLangSupportVO from = getLang(it.getFrom());
            if (null == from)
                return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND, String.format("from:%d该语言无可用的翻译模型！", it.getFrom()));
            batchTranslationTask.invoke(it,from,to,auth);
            return Response.ok();
        });
    }


    /**
     * 根据seq获取批量翻译的结果
     */
    @GetMapping("/batchQuery/{seq}")
    public Mono<Response<TranslationBatchTaskVO>> getBatchTranslationBySeq(@PathVariable("seq") String seq, @ApiAuth ApiAuthEntity auth){
        return Mono.just(seq).map(it ->{
            TtRecordVO recordVO = ttRecordDubboService.getRecordBySeq(it, auth);
            if(recordVO==null){
                //未找到翻译记录
                return Response.fail(ResponseStatus.TT_RECORD_NOT_FOUNT);
            }
            if(!recordVO.getStatus()){
                return Response.fail(ResponseStatus.TT_NOT_FOUND);
            }
            TranslationBatchTaskVO result = TranslationBatchTaskVO.builder(recordVO.getId(),recordVO.getTaskState(), JSON.parseArray(recordVO.getResult(), String.class));
            return Response.ok(result);
        });

    }

    /**
     * 获取语言支持
     */
    private TransLangSupportVO getLang(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.NIU), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }
}
