package com.yunjivip.cloud.api.ai.model;

import cn.hutool.core.lang.Assert;
import cn.hutool.core.util.ArrayUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.yunjivip.cloud.starter.provider.ai.AiServer;
import com.yunjivip.cloud.starter.provider.ai.model.ChatRequest;
import com.yunjivip.cloud.starter.provider.ai.model.Message;
import lombok.Getter;
import lombok.Setter;

/**
 * SummaryRequest 摘要请求
 * <p>
 * Created by mike on 2025/04/17
 */
@Getter
@Setter
@JsonIgnoreProperties({"attributes", "output", "messages"})
public class SummaryRequest extends ChatRequest {
    // 摘要总结系统提示词
    private static final String summarySystemPrompt = "你是一名专业的内容摘要生成助手，专注于将输入信息转化为结构化思维导图数据。" +
            "严格按照下面要求对用户输入内容进行总结，**所有字段的value值必须是字符串，不能为null，不能为空字符串**\n" +
            "**1、识别核心主体对象和核心论点，提取关键语义要素和逻辑关系**\n" +
            "**2、按信息重要性进行逐级递进式摘要，层级最深不能超过5级**\n" +
            "**3、信息密度：每节点信息熵≥2.5比特（通过删除冗余修饰词实现）**\n" +
            "**4、尽量保持总结内容精简，保证良好的阅读体验**\n" +
            "**5、总结内容输出跟原文保持一致的语种类型**\n" +
            "**6、生成有且仅有一个鲜明的根节点中心内容标题，标题需要体现主体对象和主体思想**";
    // 摘要总结系统提示词，输出json格式
    private static final String summaryOutputPlanUmlJsonSystemPrompt = summarySystemPrompt + "\n" +
            "**7、输出为思维导图形式的树形结构json数据，根节点中心内容标题作为json根节点的键**";
    private static final String[] supportImageFormats = {"png", "svg"};
    private String content; // 输入内容
    private OutputFormat outputFormat = OutputFormat.markdown; // 输出格式
    private String imageFormat = "svg"; // 图片格式, 默认 svg

    @Override
    public void initialize() {
        Assert.notBlank(content, "content must not be blank");
        String systemPrompt = summarySystemPrompt;
        if (outputFormat == OutputFormat.json
                || outputFormat == OutputFormat.image
                || outputFormat == OutputFormat.json_image
                || outputFormat == OutputFormat.markdown_image
        ) {
            Assert.isTrue(ArrayUtil.contains(supportImageFormats, imageFormat), "invalid imageFormat");
            // json或image输出格式，设置为json响应、非流式输出
            setOutput(Output.json).setStream(Boolean.FALSE);
            systemPrompt = summaryOutputPlanUmlJsonSystemPrompt;
        }
        Message systemMessage = new Message().setRole(AiServer.ROLE_SYSTEM).setContent(systemPrompt);
        Message userMessage = new Message().setRole(AiServer.ROLE_USER).setContent(content);
        setMessages(new Message[]{systemMessage, userMessage});
        setTemperature(0d); // 温度设置0，严格标准
        super.initialize();
    }

    public enum OutputFormat {
        markdown, json, image, json_image, markdown_image
    }
}
