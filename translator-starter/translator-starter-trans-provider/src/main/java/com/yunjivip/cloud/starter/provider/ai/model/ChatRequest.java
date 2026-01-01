package com.yunjivip.cloud.starter.provider.ai.model;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yunjivip.cloud.starter.provider.ai.AiServer;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.Arrays;

/**
 * ChatRequest 聊天请求
 * <p>
 * Created by mike on 2025/04/17
 */
@Getter
@Setter
@Accessors(chain = true)
@JsonIgnoreProperties("attributes")
public class ChatRequest {
    private static final String[] USABLE_ROLES = new String[]{AiServer.ROLE_SYSTEM, AiServer.ROLE_ASSISTANT, AiServer.ROLE_USER};
    private Integer maxTokens; // 最大token数
    private Double temperature; // 温度设置，范围[0, 2]
    private Double topP; // top_p设置，范围[0, 1]
    private Boolean stream; // 是否流式输出
    private JSONObject attributes; // 扩展属性
    private Output output = Output.markdown; // 输出格式, 默认markdown
    private Message[] messages; // 消息内容

    public void initialize() {
        Assert.isTrue(temperature == null || (temperature >= 0 && temperature <= 2), "temperature must at range [0,2]");
        Assert.isTrue(topP == null || (topP >= 0 && topP <= 1), "topP must at range [0,1]");
        Assert.notEmpty(messages, "messages must not be empty");
        for (Message message : messages) {
            Assert.isTrue(ArrayUtil.contains(USABLE_ROLES, message.getRole()), "role must contain in {}", Arrays.toString(USABLE_ROLES));
            Assert.notBlank(message.getContent(), "content must not be blank");
        }
    }

    public enum Output {
        markdown, json
    }
}
