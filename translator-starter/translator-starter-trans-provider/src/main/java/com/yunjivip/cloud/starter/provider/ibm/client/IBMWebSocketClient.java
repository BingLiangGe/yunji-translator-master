package com.yunjivip.cloud.starter.provider.ibm.client;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.ibm.listener.IbmWebSocketListener;
import com.yunjivip.cloud.starter.provider.ibm.model.IBMProperty;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import okhttp3.WebSocket;
import okio.ByteString;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * @author snh
 * @description: TODO
 * @date 2021/11/26
 */
@Slf4j
@Data
public class IBMWebSocketClient {

    /**
     * ws是否已经连接 1-已连接，0-未连接, -1主动关闭的连接（永久回收）
     */
    private volatile int isConnected=0;

    /**
     * IBM ws 连接
     */
    private WebSocket webSocket;

    /**
     * 会话ID
     */
    private String sid;


    /**
     * IBM 访问令牌
     */
    private String accessToken;

    /**
     *
     */
    private IBMProperty property;

    /**
     * ibm ws url
     */
    private String wsUrl;

    private volatile WsApiCodeEnum action;

    /**
     * 是否发起了 start请求
     */
    private volatile boolean start;

    /**
     * 是否发起了 end 请求
     */
    private volatile boolean end;

    /**
     * 客户端是否已经结束传输
     */
    private volatile boolean isEnd;

    private Queue<byte[]> queue=new ConcurrentLinkedQueue<>();



    //私有化构造
    private IBMWebSocketClient(){}

    /**
     * todo 貌似无法提前初始化 WebSocket
     */
    public static IBMWebSocketClient webSocketClient(WsApiCodeEnum action, String accessToken) {
        IBMWebSocketClient client = new IBMWebSocketClient();
        StringBuffer sb = new StringBuffer(IBMProperty.wsHost);
        //sb.append(property.asrApiVersion).append("?access_token=").append(accessToken).append("&model=").append(vo.getFrom().getLanguageCode());
        /*WebSocket webSocket = OkUtil.instance(sb.toString())
                .method(HttpMethod.WS).initWs(new IbmWebSocketListener(client));*/
        client.accessToken = accessToken;
        client.action = action;
//        client.webSocket=webSocket;
        //client.property = property;
        // client.wsUrl = sb.toString();
        //client.messageConsumer = messageConsumer;
        client.checkConnected();
        return client;
    }


    private volatile ByteArrayOutputStream outputStream;


    public Runnable schedule(){
        return () ->{
            if(start && queue.size()>0){
                byte[] poll = queue.poll();
                try {
                    if(outputStream==null){
                        outputStream=new ByteArrayOutputStream();
                    }
                    outputStream.write(poll);
                } catch (IOException e) {
                    e.printStackTrace();
                }
                if(outputStream.size()>=1024){
                    byte[] audio = outputStream.toByteArray();
                    outputStream.reset();
                    log.info("IBM上送音频数据, 字节数：{}",audio.length);
                    this.webSocket.send(ByteString.of(ByteBuffer.wrap(audio)));
                }
            }
            if(end && queue.size()==0){
                start=false;
                end=false;
                isEnd=true;
                log.info("IBM语音识别结束");
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("action","stop");
                jsonObject.put("content-type","audio/ogg;codecs=vorbis;");
                this.webSocket.send(jsonObject.toString());
                //发送一个空的二进制消息表示已经结束
                this.webSocket.send(ByteString.of(ByteBuffer.wrap(new byte[100])));
                try {
                    outputStream.close();
                    outputStream=null;
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };
    }

    /**
     * 主动关闭连接
     */
    protected void close(){
        this.isConnected=-1;
        this.webSocket.close(1001,"Closed");
    }

    /**
     * 是否连接
     * @param status
     * @param code
     * @param reason
     */
    public void isConnected(boolean status,int code,String reason){
        if(isConnected==-1){
            return;
        }
        if(status){
            return;
        }
        isConnected=0;
    }

    /**
     * 检查连接
     */
    public void checkConnected(){
        if(this.isConnected==0){
            if(this.webSocket!=null){
                this.webSocket.cancel();
                this.webSocket=null;
            }
            try {
                this.webSocket = OkUtil.instance(this.wsUrl).method(HttpMethod.WS)
                        .headers(getDefaultMap())
                        .initWs(new IbmWebSocketListener(this));
                this.isConnected = 1;
            }catch (Exception e){
                log.error("IBM 连接异常");
            }

        }
    }

    public Map<String,String> getDefaultMap(){
        Map<String,String> map=new HashMap<>();
        map.put("X-Watson-Learning-Opt-Out","true");
        return map;
    }

    /**
     * 开始语音识别
     * @param audioFormat
     * @param languageCode
     * @param action
     */
    public void start(AudioFormatEnum audioFormat, String languageCode, WsApiCodeEnum action){
        JSONObject start=new JSONObject();
        start.put("action","start");
        start.put("content-type","audio/ogg;codecs=vorbis;");
        //获取临时结果
        start.put("interim_results",true);
        start.put("low_latency",true);
        start.put("inactivityTimeout",-1);
        start.put("smart_formatting",true);
        start.put("profanity_filter",true);
        log.info("发送IbmStart, sid：{}, wsUrl：{}",this.sid,this.wsUrl);
        this.webSocket.send(start.toString());
    }

    /**
     * 结束识别
     * @param audioFormat
     */
    public void stop(AudioFormatEnum audioFormat){
        this.end=true;
    }


    /**
     * IBM订阅消息处理
     * @param messageInfo
     */
    public void subscribe(MessageInfo messageInfo){
        log.info("IBM消息订阅：{}",messageInfo);
        //messageConsumer.consumer(messageInfo);
    }


    public String getContentType(AudioFormatEnum audioFormat){
        switch (audioFormat){
            case PCM:
                return "audio/wav;rate=16000;";
            case OPUS_OGG:
                return "audio/ogg;codecs=opus;";
            default:
                throw new UnsupportedOperationException(String.format("audio type %s not supported!", audioFormat));
        }
    }

    public void doing(byte[] bytes){
        this.queue.offer(bytes);
    }

}
