package com.yunjivip.cloud.api.listener;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConfirmListener;
import com.yunjivip.cloud.api.components.TtRecordComponent;
import com.yunjivip.cloud.api.message.ResultMessage;
import com.yunjivip.cloud.api.message.TransCallbackMessage;
import com.yunjivip.cloud.api.message.TransProviderMessage;
import com.yunjivip.cloud.api.outreach.async.tt.NewTranxTtServiceImpl;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.property.NiuProperty;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.dubbo.service.record.TtRecordDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.niu.NiuTranslationService;
import com.yunjivip.cloud.starter.provider.niu.NiuTtRequest;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtBatchResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.dom4j.DocumentException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
@Slf4j
//@Component
public class DocTranslationListeners implements RabbitTemplate.ReturnCallback {

    @Autowired
    private NiuTranslationService niuTranslationService;

    @Autowired
    private NewTranxTtServiceImpl newTranxTtService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @DubboReference
    private TtRecordDubboService ttRecordDubboService;

    @Autowired
    private TtRecordComponent ttRecordComponent;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private NiuProperty niuProperty;

    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    @Qualifier("batchTranslationExecutor")
    private AsyncTaskExecutor executor;

    /**
     * 翻译提供者监听，监听来自.net的翻译MQ
     *
     * @param msg
     * @param channel
     * @param message
     */
    @RabbitListener(queues = "provider")
    public void translationListener(String msg, Channel channel, Message message) {
        log.info("翻译者1接收到队列消息：{}", msg);
        TransProviderMessage providerMessage = JSONObject.parseObject(msg, TransProviderMessage.class);
        taskExecutor(providerMessage, channel, message);
    }

    @RabbitListener(queues = "provider")
    public void translationListener2(String msg, Channel channel, Message message) {
        log.info("翻译者2接收到队列消息：{}", msg);
        TransProviderMessage providerMessage = JSONObject.parseObject(msg, TransProviderMessage.class);
        taskExecutor(providerMessage, channel, message);
    }


    @RabbitListener(queues = "provider")
    public void translationListener3(String msg, Channel channel, Message message) {
        log.info("翻译者3接收到队列消息：{}", msg);
        TransProviderMessage providerMessage = JSONObject.parseObject(msg, TransProviderMessage.class);
        taskExecutor(providerMessage, channel, message);
    }


    /**
     * 翻译死信队列监听
     *
     * @param msg
     * @param channel
     * @param message
     */
    @RabbitListener(queues = "provider_dlx")
    public void dlxProviderListener(String msg, Channel channel, Message message) {
        log.info("翻译提供者接收到死信队列消息：{}", msg);
        TransProviderMessage providerMessage = JSONObject.parseObject(msg, TransProviderMessage.class);
        executor.execute(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                try {
                    translationHandler(providerMessage);
                    //发送ACK确认消息消费完成
                    channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                    channel.addConfirmListener(new ConfirmListener() {
                        @Override
                        public void handleAck(long deliveryTag, boolean multiple) throws IOException {
                            log.info("消息deliveryTag：{},被正常接收", deliveryTag);
                        }

                        @Override
                        public void handleNack(long deliveryTag, boolean multiple) throws IOException {
                            log.error("消息deliveryTag：{},接收失败", deliveryTag);
                        }
                    });
                    log.info("DLX queue receiver success");
                } catch (Exception e) {
                    log.error("DLX queue receiver fail：{}", e.getMessage());
                    //这样处理是为了防止工作队列中消息溢出，直接进入到死信队列。而这个时候刚好翻译失败造成有些消息不会重试
                    Object o = redisTemplate.opsForValue().get(String.format("%s:%s", RedisPrefixKey.TRANS_DOC_MESSAGE_RETRY, providerMessage.getSeq()));
                    //尚未进行重试
                    if (o == null) {
                        log.info("死信队列消费者开始第一次重试, seq：{}, 内容：{}", providerMessage.getSeq(), providerMessage.getTexts());
                        //开始第一次重试消息
                        retry(channel, message, providerMessage.getSeq(), 1);
                        return;
                    }
                    Integer retry = (Integer) o;
                    //重试三次
                    if (retry >= 3) {
                        log.info("死信队列消息处理失败, 发送NACK");
                        //失败，并发送回调
                        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                        senderFailCallback(providerMessage);
                    } else {
                        retry+=1;
                        log.info("死信队列消费者开始第{}次重试, seq：{}, 内容：{}", retry,providerMessage.getSeq(), providerMessage.getTexts());
                        retry(channel, message, providerMessage.getSeq(), retry);
                    }
                }
            }
        });
    }


    /**
     * 消息重试
     *
     * @param channel
     * @param message
     * @param seq
     * @param retryCnt
     */
    @SneakyThrows
    public void retry(Channel channel, Message message, String seq, int retryCnt) {
        //发送NACK，并将消息重新加入队列
        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, true);
        //将重试次数信息加入到缓存
        redisTemplate.opsForValue().set(String.format("%s:%s", RedisPrefixKey.TRANS_DOC_MESSAGE_RETRY, seq), retryCnt, 12, TimeUnit.HOURS);
    }

    /**
     * 执行翻译任务
     *
     * @param providerMessage
     * @param channel
     * @param message
     */
    public void taskExecutor(TransProviderMessage providerMessage, Channel channel, Message message) {
        executor.execute(new Runnable() {
            @SneakyThrows
            @Override
            public void run() {
                try {
                    translationHandler(providerMessage);
                    //发送ACK确认消息消费完成
                    channel.basicAck(message.getMessageProperties().getDeliveryTag(), true);
                    channel.addConfirmListener(new ConfirmListener() {
                        @Override
                        public void handleAck(long deliveryTag, boolean multiple) {
                            log.info("消息deliveryTag：{},被正常接收", deliveryTag);
                        }

                        @Override
                        public void handleNack(long deliveryTag, boolean multiple) {
                            log.error("消息deliveryTag：{},接收失败", deliveryTag);
                        }
                    });
                    log.info("receiver success");
                } catch (Exception e) {
                    log.error("receiver fail：{}", e.getMessage());
                    //这样处理是为了防止工作队列中消息溢出，直接进入到死信队列。而这个时候刚好翻译失败造成有些消息不会重试
                    Object o = redisTemplate.opsForValue().get(String.format("%s:%s", RedisPrefixKey.TRANS_DOC_MESSAGE_RETRY, providerMessage.getSeq()));
                    //尚未进行重试
                    if (o == null) {
                        log.info("翻译者队列消费者开始第一次重试, seq：{}, 内容：{}", providerMessage.getSeq(), providerMessage.getTexts());
                        //开始第一次重试消息
                        retry(channel, message, providerMessage.getSeq(), 1);
                        return;
                    }
                    Integer retry = (Integer) o;
                    //重试三次
                    if (retry >= 3) {
                        log.info("翻译者队列消息处理失败, 发送NACK将消息加入死信队列");
                        //重试三次还是失败，将消息加入死信队列
                        channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
                    } else {
                        retry+=1;
                        log.info("翻译者队列消费者开始第{}次重试, seq：{}, 内容：{}", retry,providerMessage.getSeq(), providerMessage.getTexts());
                        retry(channel, message, providerMessage.getSeq(), retry);
                    }
                }
            }
        });
    }

    /**
     * 翻译处理
     *
     * @param transMessage
     */
    public void translationHandler(TransProviderMessage transMessage) throws SocketTimeoutException {
        log.info("开始处理翻译请求");
        ApiAuthEntity auth = ApiAuthEntity.builder()
                .build();
        //优先考虑新译
        TransLangSupportVO to = null;
        TransLangSupportVO from = null;
        //新译暂时不支持 en-ja / ja-en
        if((transMessage.getFrom()!=26 && transMessage.getTo()!=120)
                && (transMessage.getFrom()!=120 && transMessage.getTo()!=26)){
            to = getNewTranxLang(transMessage.getTo());
            from = getNewTranxLang(transMessage.getFrom());
        }

        List<String> resultTexts = new ArrayList<>(transMessage.getTexts().size());
        if (to == null || !to.getTtEnabled()
                || from == null || !from.getTtEnabled()) {
            String sid = SnowFlake.nextStrId();
            String texts = JSON.toJSONString(transMessage.getTexts());
            TtDictionaryDubboPO dict = ttDictionaryDubboService.findById(transMessage.getFrom(), transMessage.getTo(), texts);
            //命中字典
            if (dict != null) {
                ttRecordComponent.saveRecordAndRemoveCache(
                        sid, auth, texts, dict.getResult(),
                        dict.getFrom(), dict.getTo(),
                        0, false, true, transMessage.getSeq(), dict.getChannelCode()
                );
                resultTexts.add(dict.getResult());
                //发送回调MQ
                senderSuccessCallback(transMessage, JSON.parseArray(dict.getResult(), String.class));
                return;
            }
            //使用小牛翻译
            log.info("开始使用小牛翻译");
            from = getNiuLang(transMessage.getFrom());
            to = getNiuLang(transMessage.getTo());
            if (from == null || !from.getTtEnabled()) {
                throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND, String.format("from:%d该语言无可用的翻译模型！", from.getLangId()));
            }
            if (to == null || !to.getTtEnabled()) {
                throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND, String.format("to:%d该语言无可用的翻译模型！", to.getLangId()));
            }
            resultTexts = niuTrans(sid, from, to, transMessage.getTexts(), auth);
            if (resultTexts == null) {
                //翻译失败
                senderFailCallback(transMessage);
                return;
            }
            //翻译成功，发送MQ
            senderSuccessCallback(transMessage, resultTexts);
            return;
        }
        //使用新译翻译
        log.info("开始使用新译翻译");
        long newtranxStart = System.currentTimeMillis();
        for (String text : transMessage.getTexts()) {
            String sid = SnowFlake.nextStrId();
            TtDictionaryDubboPO dict = ttDictionaryDubboService.findById(transMessage.getFrom(), transMessage.getTo(), text);
            //命中字典
            if (dict != null) {
                ttRecordComponent.saveRecordAndRemoveCache(
                        sid, auth, text, dict.getResult(),
                        dict.getFrom(), dict.getTo(),
                        0, false, false, transMessage.getSeq(), dict.getChannelCode()
                );
                resultTexts.add(dict.getResult());
                continue;
            }
            TtChannelSelectorVO selectorVO = new TtChannelSelectorVO();
            selectorVO.setFrom(from);
            selectorVO.setTo(to);
            selectorVO.setTranslator(TranslatorNameEnum.NEWTRANX);
            String result = newTranxTtService.translation(WsApiCodeEnum.TT, sid, text, selectorVO, auth);
            if (StringUtils.isBlank(result)) {
                //抛出异常，等待重试
                throw new BusinessException(ResponseStatus.TT_NOT_FOUND);
            } else {
                resultTexts.add(result);
            }
        }
        log.info("新译文档批量翻译耗时：{}/ms", (System.currentTimeMillis() - newtranxStart));
        //翻译成功，发送MQ
        senderSuccessCallback(transMessage, resultTexts);
    }

    /**
     * 发送回调MQ
     *
     * @param providerMessage
     * @param transResult
     */
    public void senderSuccessCallback(TransProviderMessage providerMessage, List<String> transResult) {
        TransCallbackMessage callbackMessage = new TransCallbackMessage();
        callbackMessage.setSeq(providerMessage.getSeq());
        callbackMessage.setBatchCode(providerMessage.getBatchCode());
        callbackMessage.setFrom(providerMessage.getFrom());
        callbackMessage.setTo(providerMessage.getTo());
        callbackMessage.setSerialNum(providerMessage.getSerialNum());
//        callbackMessage.setFromText(providerMessage.getTexts());
        callbackMessage.setToText(transResult);
        ResultMessage success = ResultMessage.success(callbackMessage);
        log.info("翻译完成，发送回调MQ");
        rabbitTemplate.setReturnCallback(this);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                log.info("回调MQ发送失败, ack：{}, cause：{}, correlationData：{}", ack, cause, correlationData);
            } else {
                log.info("回调MQ发送成功");
            }
        });
        rabbitTemplate.convertAndSend("callback", JSON.toJSONString(success));
    }

    /**
     * 发送失败回调
     *
     * @param providerMessage
     */
    public void senderFailCallback(TransProviderMessage providerMessage) {
        TransCallbackMessage callbackMessage = new TransCallbackMessage();
        callbackMessage.setSeq(providerMessage.getSeq());
        callbackMessage.setBatchCode(providerMessage.getBatchCode());
        callbackMessage.setFrom(providerMessage.getFrom());
        callbackMessage.setTo(providerMessage.getTo());
        callbackMessage.setSerialNum(providerMessage.getSerialNum());
        callbackMessage.setFromText(providerMessage.getTexts());
        ResultMessage fail = ResultMessage.fail(ResponseStatus.TT_NOT_FOUND, callbackMessage);
        log.info("翻译失败，发送回调MQ");
        rabbitTemplate.setReturnCallback(this);
        rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
            if (!ack) {
                log.info("回调MQ发送失败, ack：{}, cause：{}, correlationData：{}", ack, cause, correlationData);
            } else {
                log.info("回调MQ发送成功");
            }
        });
        rabbitTemplate.convertAndSend("callback", JSON.toJSONString(fail));
    }

    private List<String> niuTrans(String sid, TransLangSupportVO from, TransLangSupportVO to, List<String> texts, ApiAuthEntity auth) throws SocketTimeoutException {
        long time = System.currentTimeMillis();
        ProviderTtBatchResponse response = null;
        try {
            response = niuTranslationService.translationBatch(NiuTtRequest.builder(from.getLanguageCode(), to.getLanguageCode(), niuProperty.getHost(), niuProperty.getApiKey())
                    , texts
            );
        } catch (DocumentException e) {
            log.error("NIU批量翻译失败，XML解析异常：{}", e.getMessage());
        }
        //保存记录
        ttRecordComponent.saveRecordAndRemoveCache(
                sid, auth, JSON.toJSONString(texts), response.isSuccess() ? JSON.toJSONString(response.getTexts()) : response.getMsg(),
                from.getLangId(), to.getLangId(), System.currentTimeMillis() - time,
                response.isSuccess(), true, "API", TranslatorNameEnum.NIU.name()
        );
        return response.getTexts();
    }


    /**
     * 获取小牛语言支持
     *
     * @param langId
     * @return
     */
    private TransLangSupportVO getNiuLang(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.NIU), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }

    /**
     * 获取新译语言支持
     *
     * @param langId
     * @return
     */
    private TransLangSupportVO getNewTranxLang(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.NEWTRANX), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }


    @Override
    public void returnedMessage(Message message, int replyCode, String replyText, String exchange, String routingKey) {
        log.info("sender return success" + message.toString() + "======" + replyCode + "======" + replyText + "======" + exchange + "======" + routingKey);
    }

}
