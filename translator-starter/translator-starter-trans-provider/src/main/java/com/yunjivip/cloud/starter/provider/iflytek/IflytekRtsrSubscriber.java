package com.yunjivip.cloud.starter.provider.iflytek;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.basic.Subscriber;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberBindDto;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberStartDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekRasrSubscriberInitDto;
import com.yunjivip.cloud.starter.provider.iflytek.enums.AsrSendStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

/**
 * 科大讯飞语音识别订阅者
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Setter
public class IflytekRtsrSubscriber extends Subscriber {

    private static final Logger log = LoggerFactory.getLogger(IflytekRtsrSubscriber.class);

    /**
     * 连接地址
     */
    private final String PREFIX = "wss://";

    private final String HOST = "rtasr.xfyun.cn";

    private final String PATH = "/v1/ws";

    /**
     * 初始化信息
     */
    @Getter
    private IflytekRasrSubscriberInitDto initDto;

    /**
     * 状态
     */
    private AsrSendStatusEnum status;

    /**
     * 构造器
     *
     * @param initDto
     */
    public IflytekRtsrSubscriber(IflytekRasrSubscriberInitDto initDto) {
        init(initDto);
    }

    /**
     * 初始化长连接
     *
     * @param initDto 初始化参数
     * @return
     */
    @SneakyThrows
    public void init(IflytekRasrSubscriberInitDto initDto) {
        long date = System.currentTimeMillis() / 1000L;
        HashMap<String, Object> map = Maps.newHashMap();
        String s = EncryptUtil.HmacSHA1Encrypt(Objects.requireNonNull(EncryptUtil.MD5(initDto.getAppId() + date)), initDto.getApiKey());
        map.put("signa", s);
        map.put("ts", date);
        map.put("appid", initDto.getAppId());
        map.put("lang", initDto.getLanguageCode());
        map.put("engLangType", 1);
//        if(Objects.nonNull(initDto.getVadMdn())){
//            map.put("vadMdn", initDto.getVadMdn());
//        }
        if (StringUtils.isNotBlank(initDto.getTargetLanguageCode())) {
            map.put("targetLang", initDto.getTargetLanguageCode());
            map.put("transStrategy", 2);
        }
        if (Objects.nonNull(initDto.getEngLangType())) {
            map.put("engLangType", initDto.getEngLangType());
        }
        this.webSocket = OkUtil.instance(PREFIX + HOST + PATH)
                .params(map)
                .method(HttpMethod.WS)
                .initWs(new IflytekRtsrWebSocketListener(this));
        this.initDto = initDto;
        this.mode = Optional.ofNullable(this.initDto.getMode()).map(TranslationModeEnum::name).orElse(this.mode);
    }


    @Override
    protected void reconnect() {
        init(initDto);
    }

    @Override
    public void bind(SubscriberBindDto bind) {
        this.sid = bind.getSeq();
        this.mode = bind.getMode();
        this.action = bind.getAction();
    }

    @Override
    public void start(SubscriberStartDto start) {
        this.status = AsrSendStatusEnum.MID;
        // 调用父类方法启动定时器，进行数据定时发送
        super.start(start);
    }


    @Override
    protected Flux<Void> send() {
        // 没有结束并且数据队列没有数据数据，直接返回
        if (!isEnd.get() && byteQueue.isEmpty()) {
            return Flux.empty();
        }
        byte[] buffer;
        if (!connected.get()) {
            return Flux.empty();
        }
        // 接收到结束请求，队列中也没有了数据，看看缓冲流中是否还有数据
        if (isEnd.get() && byteQueue.isEmpty() && stream.size() > 0) {
            buffer = stream.toByteArray();
            stream.reset();
        } else {
            buffer = byteQueue.poll();
        }
        if (isEnd.get() && byteQueue.isEmpty() && stream.size() == 0) {
            this.status = AsrSendStatusEnum.END;
        }
        try {
            switch (status) {
                case MID: {
                    if (Objects.nonNull(buffer)) {
                        webSocket.send(ByteString.of(buffer));
                    }
                    break;
                }
                case END: {
                    JSONObject data = new JSONObject();
                    data.put("end", true);
                    webSocket.send(ByteString.of(data.toJSONString().getBytes(StandardCharsets.UTF_8)));
                    break;
                }
            }
        } catch (Exception e) {
            log.error("科大讯飞数据传输异常：", e);
        }
        return Flux.empty();
    }

    @Override
    public void subscribe(MessageInfo messageInfo) {
        initDto.getMessageConsumer().consumer(messageInfo);
    }

    @Override
    protected void release() {
        super.release();
    }
}
