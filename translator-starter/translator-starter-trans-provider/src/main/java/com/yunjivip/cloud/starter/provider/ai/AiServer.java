package com.yunjivip.cloud.starter.provider.ai;

import com.yunjivip.cloud.starter.provider.ai.model.ChatRequest;
import com.yunjivip.cloud.starter.provider.ai.model.ChatResponse;

import java.util.function.Consumer;

/**
 * AiServer AI服务器
 * <p>
 * Created by mike on 2025/04/17
 */
public interface AiServer {

    String ROLE_SYSTEM = "system"; // 系统角色
    String ROLE_ASSISTANT = "assistant"; // ai回复的角色
    String ROLE_USER = "user"; // 用户输入角色

    /**
     * 聊天
     *
     * @param request       要求
     * @param resultHandler 结果处理程序
     */
    void chatCompletions(ChatRequest request, Consumer<ChatResponse> resultHandler);
}
