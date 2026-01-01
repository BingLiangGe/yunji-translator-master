package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.ai.AiService;
import com.yunjivip.cloud.api.ai.model.SummaryRequest;
import com.yunjivip.cloud.starter.provider.ai.model.ChatRequest;
import com.yunjivip.cloud.starter.provider.ai.model.ChatResponse;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AiController 人工智能控制器
 * <p>
 * Created by mike on 2025/04/17
 */
@RestController
@RequestMapping("/ai")
public class AiController {

    @Autowired
    private AiService aiService;

    /**
     * 聊天
     */
    @PostMapping( "/chat")
    public ResponseEntity<Publisher<ChatResponse>> chat(@RequestBody ChatRequest request) {
        return aiService.chat(request);
    }

    /**
     * 摘要总结
     */
    @PostMapping( "/summary")
    public ResponseEntity<?> summary(@RequestBody SummaryRequest request) {
        return aiService.summary(request);
    }
}
