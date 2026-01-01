package com.yunjivip.cloud.api.util;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.plantuml.FileFormat;
import net.sourceforge.plantuml.FileFormatOption;
import net.sourceforge.plantuml.SourceStringReader;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.util.function.Consumer;

/**
 * 思维导图生成工具类
 * <p>
 * Created by mike on 2025/04/17
 */
@Slf4j
public class PlantumlUtils {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 写入思维导图
     *
     * @param json         json数据
     * @param outputStream 输出流
     */
    @SneakyThrows
    public static void writeMindMapImage(String json, OutputStream outputStream, String imageFormat) {
        // 从json解析转换为 PlantUML 思维导图源代码
        String plantUMLSource = generateMindMapFromJson(json);
        log.info("plantUMLSource: \n{}", plantUMLSource);
        // 读取PlantUML 思维导图源代码
        SourceStringReader reader = new SourceStringReader(plantUMLSource);
        // 输出思维导图
        FileFormat fileFormat = FileFormat.valueOf(imageFormat.toUpperCase());
        reader.outputImage(outputStream, 0, new FileFormatOption(fileFormat));
    }

    /**
     * 获取思维导图图像流
     *
     * @param json json数据
     */
    public static byte[] getMindMapImageStream(String json, String imageFormat) {
        log.info("生成思维导图json \n{}", json);
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        writeMindMapImage(json, outputStream, imageFormat);
        return outputStream.toByteArray();
    }

    private static String generateMindMapFromJson(String json) {
        try {
            JsonNode rootNode = objectMapper.readTree(json);
            StringBuilder plantUML = new StringBuilder();
            plantUML.append("@startmindmap\n");
            plantUML.append(BackgroundColor.asMindmapDiagramStyles()).append("\n");
            buildMindMap(rootNode, plantUML, 1, level -> {
                // 按照层级添加文字背景颜色
                if (level == 1) plantUML.append(BackgroundColor.LYCOPENE);
                if (level == 2) plantUML.append(BackgroundColor.GREY_BLUE);
                if (level == 3) plantUML.append(BackgroundColor.CYAN_GREEN);
                if (level == 4) plantUML.append(BackgroundColor.SCHONBRUNN_YELLOW);
            });
            plantUML.append("@endmindmap\n");
            return plantUML.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Not a JSON: " + json, e);
        }
    }

    // 递归构建思维导图
    private static void buildMindMap(JsonNode node, StringBuilder plantUML, int level, Consumer<Integer> colorHandler) {
        if (node.isObject()) {
            // 如果是对象，则遍历对象的每个字段
            node.fieldNames().forEachRemaining(fieldName -> {
                JsonNode value = node.get(fieldName);

                String indentation = StrUtil.repeat('*', level); // 根据层级添加星号
                plantUML.append(indentation).append(" ").append(fieldName);
                colorHandler.accept(level);
                plantUML.append("\n");
                // 递归处理该字段的值
                buildMindMap(value, plantUML, level + 1, colorHandler);
            });
        } else if (node.isArray()) {
            // 如果是数组，则遍历数组元素
            node.forEach(item -> {
                String indentation = StrUtil.repeat('*', level); // 根据层级添加星号
                plantUML.append(indentation).append(" ** ").append(item.asText());
                colorHandler.accept(level);
                plantUML.append("\n");

                // 如果数组元素是对象或数组，递归处理
                if (item.isObject() || item.isArray()) {
                    buildMindMap(item, plantUML, level + 1, colorHandler);
                }
            });
        } else {
            if (StrUtil.isNotBlank(node.asText())) {
                // 如果是值（文本），直接添加到思维导图中
                String indentation = StrUtil.repeat('*', level); // 根据层级添加星号
                plantUML.append(indentation).append(" ").append(node.asText());
                colorHandler.accept(level);
                plantUML.append("\n");
            }
        }
    }

    @Getter
    @RequiredArgsConstructor
    public enum BackgroundColor {
        LYCOPENE("#FF6347"), // 番茄红
        GREY_BLUE("#B0E0E6"), // 灰蓝色
        SCHONBRUNN_YELLOW("#FBFCD9"), // 浅黄
        CYAN_GREEN("#BDFCC9"), //青绿
        ;
        private final String color;

        @Override
        public String toString() {
            return " <<" + name() + ">>";
        }

        public static String asMindmapDiagramStyles() {
            StringBuilder style = new StringBuilder("<style>\n");
            style.append("mindmapDiagram {\n");
            for (BackgroundColor backgroundColor : values()) {
                style.append("  .").append(backgroundColor.name()).append(" {\n");
                style.append("    BackgroundColor ").append(backgroundColor.getColor()).append("\n");
                style.append("  }\n");
            }
            style.append("}\n");
            style.append("</style>");
            return style.toString();
        }
    }
}
