package com.yunjivip.cloud.starter.provider.basic.ct;

import cn.hutool.json.JSONUtil;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Ct消息
 * <p>
 * Created by mike on 2025/04/25
 */
@Accessors(chain = true)
@Data(staticConstructor = "create")
public class CtMessage {
    // 消息类型
    private MessageType messageType;
    // 用户变更类型
    private UserChangedType userChangedType;
    // 消息内容
    private String content;
    // 语言ID
    private Integer langId;
    // 语言code
    private String langCode;
    // 持续时间
    private BigInteger duration;
    // 偏移量
    private BigInteger offset;
    // 用户信息
    private User user;
    // 用户列表
    private List<User> userList;
    // 翻译集合
    private Map<Integer, String> translations;

    @Accessors(chain = true)
    @Data(staticConstructor = "create")
    public static class User {
        // 用户ID
        private String userId;
        // 用户昵称
        private String nickname;
        // 头像
        private String avatar;
        // 是否为主持人
        private Boolean isHost;
        // 是否静音
        private Boolean isMuted;
        // 是否正在使用TTS
        private Boolean isUsingTts;
    }

    public enum MessageType {
        transcribing, // 转录中
        transcribed, // 转录完成
        textMessage, // 文本消息
        userChanged, // 用户变更
    }

    public enum UserChangedType {
        joined, // 加入对话
        leaved, // 离开对话，这可能是自愿的，也可能是非自愿的（例如，他们遇到网络问题）
        updated // 状态已更改（例如，他们被静音、更改了昵称）
    }

    @Override
    public String toString() {
        return JSONUtil.toJsonStr(this);
    }
}
