package com.yunjivip.cloud.dubbo.po.business;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 文本翻译
 */
@Data
public class TextTranslationPO implements Serializable {

    /**
     * 主键
     */
    private Long id;

    /**
     * app业务id
     */
    private String appBizId;

    /**
     * 唯一标识（设备号/手机号/用户id）
     */
    private String tag;

    /**
     * 记录名称
     */
    private String recordName;

    /**
     * 文件的osskey
     */
    private String txtOssKey;

    /**
     * 文本的oss地址
     */
    private String txtOssUrl;

    /**
     * 文本的大小（KB）
     */
    private Integer txtSize;

    /**
     * 源语言
     */
    private Integer fromId;

    /**
     * 目标语言
     */
    private Integer toId;

    /**
     * 是否软删除
     */
    private Boolean isDel;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;


}
