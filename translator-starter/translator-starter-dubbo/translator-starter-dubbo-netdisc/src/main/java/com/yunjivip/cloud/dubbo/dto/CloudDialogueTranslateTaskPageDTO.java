package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Description: 对话翻译分页
 * @Author: PX
 * @Date: 2021/9/25 9:54
 */
@Data
public class CloudDialogueTranslateTaskPageDTO implements Serializable {
    /**
     * 当前页码
     */
    @NotNull
    private Long page;
    /**
     * 每页显示的数据条数
     */
    @NotNull
    private Long pageSize;

    private String keyword;

    /**
     * 三方用户唯一标识
     */
    @NotBlank
    private String userId;

    /**
     * 排序规则 asc正序，默认倒序排
     */
    private String sortRule;

    /**
     * 搜索排序条件，1：按同步创建时间，2：按文件大小
     */
    private int sortType;

    /**
     * AppID
     */
    private Long appId;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;
}
