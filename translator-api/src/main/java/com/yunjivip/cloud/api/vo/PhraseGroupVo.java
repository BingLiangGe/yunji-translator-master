package com.yunjivip.cloud.api.vo;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PhraseGroupVo implements Serializable {
    private static final long serialVersionUID = 1L;
    /** 场景ID **/
    private Long sceneId;
    /** 场景名称 **/
    private String sceneName;
    /** 便捷语组ID **/
    private Long phraseId;
    /** 便捷语标题 **/
    private String title;
    /** 多行内容 **/
    private List<String> content;

}
