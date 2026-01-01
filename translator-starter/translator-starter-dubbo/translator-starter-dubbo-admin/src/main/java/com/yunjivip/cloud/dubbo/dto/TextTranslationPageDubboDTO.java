package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 文本翻译
 */
@Data
public class TextTranslationPageDubboDTO implements Serializable {

    /**
     * 页码
     */
    private Long pageNum;

    /**
     * 页大小
     */
    private Long pageSize;

    /**
     * app业务id
     */
    private String appBizId;

    /**
     * 唯一标识（设备号/手机号/用户id）
     */
    private String tag;

    /**
     * 是否根据创建时间倒排
     */
    private Boolean orderByCreateTimeDesc;

    /**
     * 是否根据文件大小倒排
     */
    private Boolean orderByTxtSizeDesc;

}
