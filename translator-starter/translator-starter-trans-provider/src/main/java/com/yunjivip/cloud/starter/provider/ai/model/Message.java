package com.yunjivip.cloud.starter.provider.ai.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * Message 消息
 * <p>
 * Created by mike on 2025/04/17
 */
@Data
@Accessors(chain = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Message {
    private String role; // 角色
    private String content; // 内容
}
