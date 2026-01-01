package com.yunjivip.cloud.api.dto;

import com.alibaba.fastjson.JSON;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.experimental.Accessors;

import java.util.List;

@Getter
@Builder
public class AsyncTransferResultDTO {

    // 任务编号
    private String taskNo;

    // 目标数据语言ID
    private Integer toDataLangId;

    // 源数据语言ID
    private Integer fromDataLangId;

    // 总时长
    private Long durationMilliseconds;

    // 所有句子文本
    private String[] allTexts;

    // 解析后的句子
    private List<PhrasesDTO> list;

    @Data
    @Accessors(chain = true)
    public static class PhrasesDTO {
        // 文本内容
        private String text;
        // 翻译结果
        private String toText;
        // 偏移时间(毫秒)
        private Long offsetMilliseconds;
        // 持续时间(毫秒)
        private Long durationMilliseconds;
    }

    @Override
    public String toString() {
        return JSON.toJSONString(this);
    }
}
