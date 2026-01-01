package com.yunjivip.cloud.api.vo;

import lombok.Data;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/20
 */
@Data
public class TranslationBatchTaskVO {

    /**
     * 记录标识
     */
    private String sid;

    /**
     * 任务状态
     */
    private Integer taskState;

    /**
     * 翻译后的文本内容
     */
    private List<String> texts;

    public static TranslationBatchTaskVO builder(String sid,Integer taskState, List<String> texts){
        TranslationBatchTaskVO translationVO = new TranslationBatchTaskVO();
        translationVO.setSid(sid);
        translationVO.setTaskState(taskState);
        translationVO.setTexts(texts);
        return translationVO;
    }
}
