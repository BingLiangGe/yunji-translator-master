package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpStatus;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.provider.ai.AiConfig;
import com.yunjivip.cloud.starter.provider.ai.AiException;
import com.yunjivip.cloud.starter.provider.ai.AiServer;
import com.yunjivip.cloud.starter.provider.ai.Errors;
import com.yunjivip.cloud.starter.provider.ai.model.ChatRequest;
import com.yunjivip.cloud.starter.provider.ai.model.ChatResponse;
import lombok.extern.slf4j.Slf4j;
import okhttp3.OkHttpClient;
import okhttp3.Response;
import okio.BufferedSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * MicrosoftOpenAiServer 微软OpenAi
 * <p>
 * Created by mike on 2025/04/16
 */
@Slf4j
@Component("openaiAiServer")
public class MicrosoftOpenAi implements AiServer {

    private static final String openAiUrl = "https://{endpoint}.openai.azure.com/openai/deployments/{deployment}/chat/completions?api-version={apiVersion}";
    private static final OkHttpClient client = OkUtil.newClient(false, false, 10, 300, 300);
    @Autowired
    private AiConfig aiConfig;

    @Override
    public void chatCompletions(ChatRequest request, Consumer<ChatResponse> resultHandler) {
        try {
            request.initialize();
            if (request.getOutput() == ChatRequest.Output.json) {
                JSONObject attributes = Optional.ofNullable(request.getAttributes()).orElse(new JSONObject());
                attributes.put("response_format", Collections.singletonMap("type", "json_object"));
                request.setAttributes(attributes);
            }
            AiConfig.Openai openai = aiConfig.getOpenai();
            Map<String, String> urlVariables = new HashMap<>();
            urlVariables.put("endpoint", openai.getEndpoint());
            urlVariables.put("deployment", openai.getDeployment());
            urlVariables.put("apiVersion", openai.getApiVersion());
            JSONObject body = new JSONObject();
            body.put("messages", request.getMessages());
            body.put("stream", Optional.ofNullable(request.getStream()).orElse(false));
            body.put("max_tokens", Optional.ofNullable(request.getMaxTokens()).orElse(openai.getMaxTokens()));
            body.put("temperature", Optional.ofNullable(request.getTemperature()).orElse(openai.getTemperature()));
            body.put("top_p", Optional.ofNullable(request.getTopP()).orElse(openai.getTopP()));
            body.put("model", openai.getModel());
            body.put("frequency_penalty", 0); // 避免重复内容
            body.put("presence_penalty", 0); // 避免引入无关主题
            Optional.ofNullable(request.getAttributes()).ifPresent(body::putAll);
            try (Response response = OkUtil.instance(client, StrUtil.format(openAiUrl, urlVariables))
                    .method(HttpMethod.POST)
                    .header("api-key", openai.getRandomApiKey())
                    .contentType("application/json")
                    .body(body)
                    .executeUnClosingResponse()) {
                handleResponse(response, request, resultHandler);
            }
        } catch (AiException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new AiException(HttpStatus.HTTP_BAD_REQUEST, Errors.invalid_request, e.getMessage());
        }catch (Exception e) {
            log.error("==》微软OpenAi调用chatCompletions异常", e);
            throw new AiException(HttpStatus.HTTP_BAD_REQUEST, Errors.unknown, e.getMessage());
        }
    }

    private void handleResponse(Response response, ChatRequest request, Consumer<ChatResponse> resultHandler) throws IOException {
        if (response != null && response.body() != null) {
            if (!response.isSuccessful()) {
                JSONObject error = JSON.parseObject(response.body().string()).getJSONObject("error");
                log.error("==》微软OpenAi调用异常, httpStatus: {}, error: {}", response.code(), error);
                throw new AiException(HttpStatus.HTTP_BAD_REQUEST, parseError(error), error.getString("message"));
            }
            BufferedSource source = response.body().source();
            if (Boolean.TRUE.equals(request.getStream())) { // 流式输出处理
                String groupId = SnowFlake.nextStrId();
                for (String line; source.isOpen() && (line = source.readUtf8Line()) != null; ) {
                    if (StrUtil.isNotBlank(line)) {
                        line = StrUtil.removePrefix(line, "data: ");
                        if ("[DONE]".equals(line)) {
                            resultHandler.accept(ChatResponse.end());
                            break;
                        }
                        JSONObject origin = JSON.parseObject(line);
                        if ("".equals(origin.get("id"))) {
                            resultHandler.accept(ChatResponse.start());
                            continue;
                        }
                        JSONObject message = (JSONObject) JSONPath.eval(origin, "$.choices[0].delta");
                        boolean stop = "stop".equals(JSONPath.eval(origin, "$.choices[0].finish_reason"));
                        resultHandler.accept(ChatResponse.create()
                                .setGroupId(groupId)
                                .setCreated(origin.getLong("created"))
                                .setMessage(message.getString("role"), message.getString("content"))
                                .setStatus(stop ? ChatResponse.Status.END : ChatResponse.Status.DOING));
                    }
                }
            } else {
                JSONObject origin = JSON.parseObject(source.readUtf8());
                JSONObject message = (JSONObject) JSONPath.eval(origin, "$.choices[0].message");
                resultHandler.accept(ChatResponse.create()
                        .setCreated(origin.getLong("created"))
                        .setMessage(message.getString("role"), message.getString("content"))
                        .setStatus(ChatResponse.Status.END));
            }
        }
    }

    private Errors parseError(JSONObject error) {
        String code = error.getString("code");
        String type = error.getString("type");
        if ("invalid_request_error".equals(type)) return Errors.invalid_request;
        if ("429".equals(code)) return Errors.request_rate_limit;
        return Errors.unknown;
    }
}
