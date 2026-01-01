package com.yunjivip.cloud.starter.provider.iflytek;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.basic.Subscriber;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberBindDto;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberStartDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekSubscriberInitDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekAsrSubscriberStartDto;
import com.yunjivip.cloud.starter.provider.iflytek.enums.AsrSendStatusEnum;
import lombok.Getter;
import lombok.Setter;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Flux;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 科大讯飞语音识别订阅者
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Setter
public class IflytekAsrSubscriber extends Subscriber {

    private static final Logger log = LoggerFactory.getLogger(IflytekAsrSubscriber.class);

    /**
     * 连接地址
     */
    private final String PREFIX = "wss://";

    private final String HOST = "iat-api.xfyun.cn";

    private final String PATH = "/v2/iat";

    /**
     * @see com.yunjivip.cloud.core.enums.WsApiCodeEnum
     */
    @Getter
    private String action;

    /**
     * 初始化信息
     */
    @Getter
    private IflytekSubscriberInitDto initDto;

    /**
     * 状态
     */
    private AsrSendStatusEnum status;

    /**
     * 构造器
     *
     * @param initDto
     */
    public IflytekAsrSubscriber(IflytekSubscriberInitDto initDto) {
        init(initDto);
    }

    /**
     * 初始化长连接
     *
     * @param initDto 初始化参数
     * @return
     */
    public void init(IflytekSubscriberInitDto initDto) {
        SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        format.setTimeZone(TimeZone.getTimeZone("GMT"));
        String date = format.format(new Date());
        this.webSocket = OkUtil.instance(PREFIX + HOST + PATH)
                .params("authorization", sign(initDto.getApiKey(), initDto.getApiSecret(), date))
                .params("date", date)
                .params("host", HOST)
                .method(HttpMethod.WS)
                .initWs(new IflytekAsrWebSocketListener(this));
        this.initDto = initDto;
    }


    @Override
    protected void reconnect() {
        init(initDto);
    }

    @Override
    public void bind(SubscriberBindDto bind) {
        this.sid = bind.getSid();
        this.action = bind.getAction();
    }

    @Override
    public void start(SubscriberStartDto start) {
        IflytekAsrSubscriberStartDto iflytek = (IflytekAsrSubscriberStartDto) start;
        this.status = AsrSendStatusEnum.FIRST;
        // 调用父类方法启动定时器，进行数据定时发送
        super.start(iflytek);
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
        if(isEnd.get() && byteQueue.isEmpty() && stream.size()  == 0){
            this.status = AsrSendStatusEnum.END;
        }
        try {
            switch (status) {
                case FIRST: {
                    status = AsrSendStatusEnum.MID;
                    JSONObject frame = new JSONObject();
                    //第一帧必须发送
                    JSONObject business = new JSONObject();
                    JSONObject common = new JSONObject();
                    //每一帧都要发送
                    JSONObject data = new JSONObject();
                    // 填充common
                    common.put("app_id", initDto.getAppId());
                    //填充business
                    business.put("language", getStartDto().getLanguageCode());
                    business.put("domain", "iat");
                    // 如果是香港繁体，语言设置为中文，追加参数进行繁体设置
                    if ("zh_hk".equals(getStartDto().getLanguageCode())) {
                        business.put("language", "zh_cn");
                        // zh-cn :简体中文（默认值）zh-hk :繁体香港(若未授权不生效，在控制台可免费开通)
                        business.put("rlang", "zh-hk");
                    }
                    //方言请在控制台添加试用，添加后即展示应参数相值,否则默认是普通话
                    business.put("accent", StringUtils.isNotBlank(getStartDto().getDialectCode()) ? getStartDto().getDialectCode() : "mandarin");
                    //动态修正 https://www.xfyun.cn/doc/asr/voicedictation/API.html#%E6%8E%A5%E5%8F%A3%E8%B0%83%E7%94%A8%E6%B5%81%E7%A8%8B
                    business.put("dwa", "wpgs");
                    //business.put("nunum", 0);
                    //business.put("ptt", 0);//标点符号
                    //business.put("vinfo", 1);
                    //business.put("nbest", 5);// 句子多候选(若未授权不生效，在控制台可免费开通)
                    //business.put("wbest", 3);// 词级多候选(若未授权不生效，在控制台可免费开通)
                    //填充data
                    data.put("status", AsrSendStatusEnum.FIRST.getStatus());
                    data.put("format", "audio/L16;rate=16000");
                    data.put("encoding", "raw");
                    data.put("audio", Base64.getEncoder().encodeToString(buffer));
                    //填充frame
                    frame.put("common", common);
                    frame.put("business", business);
                    frame.put("data", data);
                    webSocket.send(frame.toString());
                    break;
                }
                case MID: {
                    JSONObject frame = new JSONObject();
                    JSONObject data = new JSONObject();
                    data.put("status", AsrSendStatusEnum.MID.getStatus());
                    data.put("format", "audio/L16;rate=16000");
                    data.put("encoding", "raw");
                    data.put("audio", Base64.getEncoder().encodeToString(buffer));
                    frame.put("data", data);
                    webSocket.send(frame.toString());
                    break;
                }
                case END: {
                    JSONObject frame = new JSONObject();
                    JSONObject data = new JSONObject();
                    data.put("status", AsrSendStatusEnum.END.getStatus());
                    data.put("format", "audio/L16;rate=16000");
                    data.put("encoding", "raw");
                    data.put("audio", "");
                    frame.put("data", data);
                    webSocket.send(frame.toString());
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

    @SneakyThrows
    public String sign(String apiKey, String apiSecret, String date) {
        URL url = new URL("https://" + HOST + PATH);
        String builder = "host: " + url.getHost() + "\n" + "date: " + date + "\n" + "GET " + url.getPath() + " HTTP/1.1";
        Charset charset = StandardCharsets.UTF_8;
        Mac mac = Mac.getInstance("hmacsha256");
        SecretKeySpec spec = new SecretKeySpec(apiSecret.getBytes(charset), "hmacsha256");
        mac.init(spec);
        byte[] hexDigits = mac.doFinal(builder.getBytes(charset));
        String sha = Base64.getEncoder().encodeToString(hexDigits);
        String authorization = String.format("api_key=\"%s\", algorithm=\"%s\", headers=\"%s\", signature=\"%s\"", apiKey, "hmac-sha256", "host date request-line", sha);
        return Base64.getEncoder().encodeToString(authorization.getBytes(charset));
    }

    @Override
    protected void release() {
        super.release();
    }
}
