package com.yunjivip.cloud.api.outreach.model;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import lombok.Data;

import java.io.Serializable;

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
     * 唯一标识
     */
    private String sid;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 失败消息
     */
    private String msg;

    /**
     * 返回数据
     */
    private String data;

    /**
     * 是否是最终的结果
     */
    private boolean isLast;

    /**
     * 耗时
     */
    private long time;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 目标语言id
     */
    private Integer tofrom;

    /**
     * 源文本
     */
    private String text;

    /**
     * 目标语言文本
     */
    private String toText;

    /**
     * 是否为新录入的字典记录（content与result从未有过该翻译的内容）
     */
    private boolean isNewDictionary = true;

    /**
     * 翻译者
     */
    private String channelCode;

    /**
     * 失败结果
     */
    private String test;

    /**
     * app业务id
     */
    private String appBizId;

    /**
     * 使用者唯一标识
     */
    private String tag;

    /**
     * ip地址
     */
    private String ip;

    public MessageInfo() {

    }

    public static MessageInfo fail(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, String msg,
                                   ApiAuthEntity auth) {
        MessageInfo messageInfo = new MessageInfo();
        messageInfo.msg = msg;
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.channelCode = channelCode;
        messageInfo.mode = mode.name();
        messageInfo.isLast = true;
        messageInfo.isNewDictionary = false;
        messageInfo.test = "识别失败";
        messageInfo.appBizId = auth.getAppBizId();
        messageInfo.tag = auth.getTag();
        messageInfo.ip = auth.getIp();
        return messageInfo;
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, String data, long time, boolean isLast,
                                      ApiAuthEntity auth, Integer from, Integer toFrom, String toText) {
        MessageInfo messageInfo = new MessageInfo();
        if (isLast && 0 != time) messageInfo.time = System.currentTimeMillis() - time;
        messageInfo.action = action.name();
        messageInfo.sid = sid;
        messageInfo.mode = mode.name();
        messageInfo.data = data;
        messageInfo.text = data;
        messageInfo.toText= toText;
        messageInfo.isLast = isLast;
        messageInfo.channelCode = channelCode;
        messageInfo.success = true;
        messageInfo.appBizId = auth.getAppBizId();
        messageInfo.tag = auth.getTag();
        messageInfo.ip = auth.getIp();
        messageInfo.from = from;
        messageInfo.tofrom=toFrom;
        return messageInfo;
    }

    public static MessageInfo success(String sid, WsApiCodeEnum action, TranslationModeEnum mode, String channelCode, long time, String data,
                                      ApiAuthEntity auth, Integer from, Integer toFrom, String toText) {
        return success(sid, action, mode, channelCode, data, time, true, auth, from, toFrom, toText);
    }
}