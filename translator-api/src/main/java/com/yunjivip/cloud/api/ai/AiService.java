package com.yunjivip.cloud.api.ai;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yunjivip.cloud.api.ai.model.SummaryRequest;
import com.yunjivip.cloud.api.util.PlantumlUtils;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.provider.ai.AiException;
import com.yunjivip.cloud.starter.provider.ai.AiServer;
import com.yunjivip.cloud.starter.provider.ai.AiServerFactory;
import com.yunjivip.cloud.starter.provider.ai.Errors;
import com.yunjivip.cloud.starter.provider.ai.model.ChatRequest;
import com.yunjivip.cloud.starter.provider.ai.model.ChatResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.core.publisher.Sinks;

import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

/**
 * AiService 人工智能服务
 * <p>
 * Created by mike on 2025/04/17
 */
@Slf4j
@Component
public class AiService {

    @Autowired
    private AiServerFactory aiServerFactory;
    @Autowired
    private OSSClient ossClient;
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 聊天
     */
    public ResponseEntity<Publisher<ChatResponse>> chat(ChatRequest request) {
        try {
            AiServer aiServer = aiServerFactory.getAiServer();
            if (request.getStream() == Boolean.TRUE) {
                // 流式输出处理
                Sinks.Many<ChatResponse> sink = Sinks.many().unicast().onBackpressureBuffer();
                aiServer.chatCompletions(request, response -> {
                    sink.tryEmitNext(response);
                    if (response.getStatus() == ChatResponse.Status.END
                            || response.getStatus() == ChatResponse.Status.ERROR) {
                        // 结束或者错误时，完成响应
                        sink.tryEmitComplete();
                    }
                });
                return ResponseEntity.ok()
                        .contentType(MediaType.TEXT_EVENT_STREAM) // 设置SSE流式响应
                        .body(sink.asFlux());
            }
            // 非流式输出处理
            Sinks.One<ChatResponse> sink = Sinks.one();
            aiServer.chatCompletions(request, sink::tryEmitValue);
            return ResponseEntity.ok(sink.asMono());
        } catch (AiException e) {
            return ResponseEntity.ok(Mono.just(e.getErrorResponse()));
        }
    }

    /**
     * 摘要总结
     */
    @SneakyThrows
    public ResponseEntity<?> summary(SummaryRequest request) {
        try {
            AiServer aiServer = aiServerFactory.getAiServer();
            AtomicReference<ChatResponse> responseRef = new AtomicReference<>();
            // 调用ai，进行摘要总结
            aiServer.chatCompletions(request, responseRef::set);
            ChatResponse response = responseRef.get();
            // 输出为image时, 调用plantuml画思维导图
            if (request.getOutputFormat() == SummaryRequest.OutputFormat.image
                    || request.getOutputFormat() == SummaryRequest.OutputFormat.json_image
                    || request.getOutputFormat() == SummaryRequest.OutputFormat.markdown_image
            ) {
                String content = response.getMessage().getContent();
                if (content == null) {
                    return ResponseEntity.ok(Response.fail(ResponseStatus.SERVICE_UNAVAILABLE));
                }
                byte[] imageBytes = PlantumlUtils.getMindMapImageStream(content, request.getImageFormat());
                // 响应json和图片url
                if (request.getOutputFormat() == SummaryRequest.OutputFormat.json_image
                        || request.getOutputFormat() == SummaryRequest.OutputFormat.markdown_image) {
                    // 根据json生成markdown
                    if (request.getOutputFormat() == SummaryRequest.OutputFormat.markdown_image) {
                        content = createMarkdownText(content);
                    }
                    String ossKey = IdUtil.simpleUUID() + "." + request.getImageFormat();
                    String url = ossClient.put(OSSFolderEnum.AI_SUMMARY, ossKey, imageBytes, "." + request.getImageFormat());
                    return ResponseEntity.ok(Response.ok(new JSONObject()
                            .fluentPut("content", content)
                            .fluentPut("url", url)
                    ));
                } else {
                    // 响应图片二进制消息
                    return ResponseEntity.ok()
                            .contentType(MediaType.parseMediaType("image/" + request.getImageFormat()))
                            .contentLength(imageBytes.length)
                            .body(new ByteArrayResource(imageBytes));
                }
            }
            return ResponseEntity.ok(Response.ok(response));
        } catch (AiException e) {
            return ResponseEntity.ok(handleErrors(e));
        }
    }

    @SneakyThrows
    private String createMarkdownText(String jsonContent) {
        JsonNode root = objectMapper.readTree(jsonContent);
        StringBuilder markdown = new StringBuilder();
        root.fields().forEachRemaining(entry -> {
            markdown.append("# ").append(entry.getKey()).append("\n\n");
            for (Iterator<Map.Entry<String, JsonNode>> it = entry.getValue().fields(); it.hasNext(); ) {
                Map.Entry<String, JsonNode> section = it.next();
                markdown.append("## ").append(section.getKey()).append("\n");
                processNode(section.getValue(), markdown, 1);
                markdown.append("\n");
            }
        });
        return markdown.toString();
    }

    private void processNode(JsonNode node, StringBuilder md, int depth) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            for (int index = 0; fields.hasNext(); index++) {
                Map.Entry<String, JsonNode> entry = fields.next();
                String quote = StrUtil.repeat(">", depth);
                if (depth == 1) { // 三级标题
                    quote = (index != 0 ? quote + "\n" : "") + quote + " ### " + entry.getKey();
                } else if (depth == 2) { // 四级加粗
                    quote = (index != 0 ? quote + "\n" : "") + quote + " **" + entry.getKey() + "**";
                } else { // 其他
                    quote = quote + " " + entry.getKey();
                }
                md.append(quote).append("\n");
                processNode(entry.getValue(), md, depth + 1);
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                processNode(item, md, depth);
            }
        } else if (node.isTextual()) {
            String quote = StrUtil.repeat(">", depth);
            md.append(quote).append(" - ").append(node.asText()).append("\n");
        }
    }

    private Response<?> handleErrors(AiException e) {
        log.error("AI服务异常, error: {}", e.getErrorResponse(), e);
        try {
            ChatResponse.Error error = e.getErrorResponse().getError();
            Errors errors = Errors.valueOf(error.getType());
            if (errors == Errors.unknown) {
                return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
            } else if (errors == Errors.invalid_request) {
                return Response.fail(ResponseStatus.BAD_REQUEST);
            } else if (errors == Errors.request_rate_limit) {
                return Response.fail(ResponseStatus.TOO_MANY_REQUESTS);
            }
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        } catch (Exception ex) {
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
