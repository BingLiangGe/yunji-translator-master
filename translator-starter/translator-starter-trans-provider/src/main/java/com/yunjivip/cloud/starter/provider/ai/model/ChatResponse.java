package com.yunjivip.cloud.starter.provider.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.ai.Errors;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Optional;

/**
 * ChatResponse 聊天响应
 * <p>
 * Created by mike on 2025/04/17
 */
@Accessors(chain = true)
@Data(staticConstructor = "create")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ChatResponse {
    private String groupId; // 数据组ID
    private String id = SnowFlake.nextStrId(); // 数据ID
    private Long created; // 创建时间
    private Message message; // 消息对象
    private Status status; // 请求结果状态
    private Error error; // 错误信息

    public ChatResponse setMessage(String role, String content) {
        this.message = new Message().setRole(role).setContent(content);
        return this;
    }

    public enum Status {
        START, DOING, END, ERROR
    }

    public static ChatResponse start() {
        return new ChatResponse()
                .setCreated(System.currentTimeMillis() / 1000L)
                .setStatus(Status.START);
    }

    public static ChatResponse end() {
        return new ChatResponse()
                .setCreated(System.currentTimeMillis() / 1000L)
                .setStatus(Status.END);
    }

    public static ChatResponse error(int code, Errors errors, String message) {
        return error(String.valueOf(code), errors, message);
    }

    public static ChatResponse error(String code, Errors errors, String message) {
        String type = Optional.ofNullable(errors).map(Enum::name).orElse(null);
        return new ChatResponse().setId(null)
                .setError(new Error().setCode(code).setType(type).setMessage(message))
                .setStatus(Status.ERROR);
    }

    @Data
    @Accessors(chain = true)
    public static class Error {
        private String code;
        private String type;
        private String message;
    }
}
