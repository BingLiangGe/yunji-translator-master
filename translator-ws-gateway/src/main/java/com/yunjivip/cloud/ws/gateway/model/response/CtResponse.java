package com.yunjivip.cloud.ws.gateway.model.response;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.map.MapUtil;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.basic.ct.CtMessage;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigInteger;
import java.util.List;

/**
 * Ct对话翻译响应对象
 * <p>
 * Created by mike on 2025/04/25
 *
 * @see BaseResponse
 */
@Getter
@Setter
public class CtResponse extends BaseResponse {
    /**
     * 消息类型
     */
    private MessageType type;
    /**
     * 消息数据
     */
    private MessageData data;

    public enum MessageType {
        asr, // asr消息
        text, // 文本消息
        userChanged; // 用户消息
    }

    public interface MessageData {
    }

    @Data
    @Accessors(chain = true)
    public static class Asr implements MessageData {
        private String asrSid; // 一句话唯一标识
        private Boolean isLast; // 是否为最后一次的返回
        private String content; // 原文消息内容
        private String transContent; // 翻译消息内容
        private Integer langId; // 语言ID
        private BigInteger duration; // 持续时间
        private BigInteger offset; // 偏移量
        private Boolean noMatch; // 是否未识别到结果
        private User user; // 用户信息
    }

    @Data
    @Accessors(chain = true)
    public static class Text implements MessageData {
        private String content; // 消息内容
    }

    @Data
    @Accessors(chain = true)
    public static class UserChanged implements MessageData {
        private UserChangedType type; // 用户变更类型
        private List<User> userList; // 用户列表
    }

    @Data
    @Accessors(chain = true)
    public static class User {
        private String userId; // 用户ID
        private String nickname; // 用户昵称
        private String avatar; // 头像
        private Boolean isHost; // 是否为主持人
        private Boolean isMuted; // 是否静音
        private Boolean isUsingTts; // 是否正在使用TTS
    }

    public enum UserChangedType {
        joined, // 加入对话
        leaved, // 离开对话，这可能是自愿的，也可能是非自愿的（例如，他们遇到网络问题）
        updated // 状态已更改（例如，他们被静音、更改了昵称）
    }

    public CtResponse fail(ResponseStatus status) {
        CtResponse response = new CtResponse();
        response.setCode(status.value());
        response.setMsg(status.reasonZh());
        return response;
    }

    public CtResponse toResponse(MessageInfo messageInfo) {
        CtMessage ctMessage = (CtMessage) messageInfo.getObjectData();
        CtResponse response = new CtResponse();
        response.setSeq(getSeq());
        response.setAction(getAction());
        if (ctMessage.getMessageType() == CtMessage.MessageType.transcribing
                || ctMessage.getMessageType() == CtMessage.MessageType.transcribed) {
            response.setType(MessageType.asr);
            response.setData(new Asr()
                    .setAsrSid(messageInfo.getAsrSid())
                    .setIsLast(messageInfo.isLast())
                    .setNoMatch(messageInfo.getNoMatch())
                    .setLangId(ctMessage.getLangId())
                    .setContent(ctMessage.getContent())
                    .setTransContent(MapUtil.getStr(ctMessage.getTranslations(), ctMessage.getLangId()))
                    .setDuration(ctMessage.getDuration())
                    .setOffset(ctMessage.getOffset())
                    .setUser(BeanUtil.copyProperties(ctMessage.getUser(), User.class)));
        } else if (ctMessage.getMessageType() == CtMessage.MessageType.textMessage) {
            response.setType(MessageType.text);
            response.setData(new Text().setContent(ctMessage.getContent()));
        } else if (ctMessage.getMessageType() == CtMessage.MessageType.userChanged) {
            response.setType(MessageType.userChanged);
            response.setData(new UserChanged()
                    .setType(UserChangedType.valueOf(ctMessage.getUserChangedType().name()))
                    .setUserList(BeanUtil.copyToList(ctMessage.getUserList(), User.class)));
        }
        return response;
    }
}
