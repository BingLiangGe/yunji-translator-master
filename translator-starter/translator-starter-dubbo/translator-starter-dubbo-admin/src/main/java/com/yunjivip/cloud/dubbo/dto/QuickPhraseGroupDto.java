package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
/**
 * RPC 层用：便捷语分组数据传输对象
 */
public class QuickPhraseGroupDto implements Serializable {
    private static final long serialVersionUID = 1L;
    /** 场景ID **/
    private Integer sceneId;
    /** 应用场景名称 **/
    private String sceneName;

    /** 便捷语标题 **/
    private String title;
    /** 便捷语内容(多行） **/
    private List<String> content;

}
