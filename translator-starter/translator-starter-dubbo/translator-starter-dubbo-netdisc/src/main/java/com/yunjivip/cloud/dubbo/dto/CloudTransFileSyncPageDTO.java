package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author snh
 * @description: 分页查询模块中同步的文件数据
 * @date 2021/8/25
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTransFileSyncPageDTO implements Serializable {

    @NotNull
    private Integer page;

    @NotNull
    private Integer pageSize;

    /**
     * 所属模块 1 语音速记、2录音转写、3拍照翻译、4对话翻译、5 文本翻译、6同声传译
     */
    @NotNull
    private Integer model;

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
