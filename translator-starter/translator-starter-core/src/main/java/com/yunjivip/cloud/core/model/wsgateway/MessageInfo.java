package com.yunjivip.cloud.core.model.wsgateway;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;

import java.io.Serializable;
import java.math.BigInteger;

/**
 * 消息消费信息
 *
 * @author: X-TAN
 * @date: 2021-05-11 10:52
 */
@Data
public class MessageInfo implements Serializable {
    /**
     * 业务类型
     */
    private String mode;

    /**
     * 访问接口类型
     */
    private String action;

    /**
     * 请求唯一标识
     */
    private String seq;

    /**
     * 一句话的唯一标识
     */
    private String sid;

    /**
     * ASR 一句话的唯一标识
     */
    private String asrSid;

    /**
     * 顺序
     */
    private Integer segId;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 合并ID
     */
    private String mergerId;

    /**
     * 失败消息
     */
    private String msg;

    /**
     * 返回数据
     */
    private String data;

    /**
     * 返回对象数据
     */
    private Object objectData;

    /**
     * 翻译后的数据
     */
    private String transData;

    /**
     * 是否是最终的结果
     */
    private boolean isLast;

    /**
     * 耗时
     */
    private long time;

    /**
     * 是否为新录入的字典记录（content与result从未有过该翻译的内容）
     * 告诉消费者，在保存记录的时候，这个并非是一个新的字典值
     */
    private boolean isNewDictionary = true;

    private ResponseStatus responseStatus;

    /**
     * 断开原因为会话关闭
     */
    private Boolean causeBySessionStopped;

    /**
     * 翻译者
     */
    private String channelCode;

    /**
     * 原语言id
     */
    private Integer langId;

    /**
     * 翻译目标语言id
     */
    private Integer targetLangId;

    /**
     * 识别持续时间
     */
    private BigInteger duration;

    /**
     * 识别偏移量
     */
    private BigInteger offset;

    /**
     * 是否未识别到结果
     */
    private Boolean noMatch;

    /**
     * 说话人ID
     */
    private String speakerId;

    public MessageInfo() {

    }

    public static MessageInfo simpleOk(String channelCode, String data) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.data = data;
        messageInfo.channelCode = channelCode;
        messageInfo.success = true;
        messageInfo.isLast = true;
        return messageInfo;
    }

    public static MessageInfo simpleFailed(String channelCode, String msg) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.channelCode = channelCode;
        messageInfo.success = false;
        messageInfo.msg = msg;
        return messageInfo;
    }

    public static MessageInfo fail(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, String msg) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.msg = msg;
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.channelCode = channelCode;
        messageInfo.mode = mode.name();
        messageInfo.isLast = true;
        messageInfo.isNewDictionary = false;
        return messageInfo;
    }

    public static MessageInfo fail(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, ResponseStatus responseStatus) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.responseStatus = responseStatus;
        messageInfo.msg = responseStatus.reasonZh();
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.channelCode = channelCode;
        messageInfo.mode = mode.name();
        messageInfo.isLast = true;
        messageInfo.isNewDictionary = false;
        return messageInfo;
    }

    public static MessageInfo disConnect(String sid, String seq, String action, String mode, String channelCode) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.setResponseStatus(ResponseStatus.DISCONNECT);
        messageInfo.setSeq(seq);
        messageInfo.setSid(sid);
        messageInfo.setMode(mode);
        messageInfo.setAction(action);
        messageInfo.setChannelCode(channelCode);
        messageInfo.setLast(true);
        return messageInfo;
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, String data, Integer langId, long time, boolean isLast) {
        MessageInfo messageInfo = new MessageInfo();
        if (isLast && 0 != time) {
            messageInfo.time = System.currentTimeMillis() - time;
        }
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.mode = mode.name();
        messageInfo.data = data;
        messageInfo.isLast = isLast;
        messageInfo.channelCode = channelCode;
        messageInfo.success = true;
        messageInfo.langId = langId;
        return messageInfo;
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, Object objectData, Integer langId, long time, boolean isLast) {
        MessageInfo messageInfo = new MessageInfo();
        if (isLast && 0 != time) {
            messageInfo.time = System.currentTimeMillis() - time;
        }
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.mode = mode.name();
        messageInfo.objectData = objectData;
        messageInfo.isLast = isLast;
        messageInfo.channelCode = channelCode;
        messageInfo.success = true;
        messageInfo.langId = langId;
        return messageInfo;
    }

    public static MessageInfo success(String sid, String asrSid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, String data, Integer langId, long time, boolean isLast) {
        MessageInfo messageInfo = new MessageInfo();
        if (isLast && 0 != time) {
            messageInfo.time = time;
        }
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.asrSid = asrSid;
        messageInfo.mode = mode.name();
        messageInfo.data = data;
        messageInfo.isLast = isLast;
        messageInfo.channelCode = channelCode;
        messageInfo.success = true;
        messageInfo.langId = langId;
        messageInfo.isNewDictionary = false;
        return messageInfo;
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, long time, String data) {
        return success(sid, action, mode, channelCode, data, null, time, true);
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, Integer langId, long time, String data) {
        return success(sid, action, mode, channelCode, data, langId, time, true);
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, long time, Object objectData, Boolean isLast) {
        return success(sid, action, mode, channelCode, objectData, null, time, isLast);
    }

    public void setResponseStatus(ResponseStatus responseStatus) {
        this.responseStatus = responseStatus;
        this.msg = responseStatus.reasonZh();
    }

    @JSONField(serialize = false)
    public boolean isDisConnected() {
        return responseStatus == ResponseStatus.DISCONNECT ||
                responseStatus == ResponseStatus.SERVER_DISCONNECT ||
                responseStatus == ResponseStatus.CLIENT_DISCONNECT;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
