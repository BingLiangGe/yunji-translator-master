package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@Data
public class TransDefaultSupportVO {

    /**
     * id
     */
    private Integer id;

    /**
     * 通道名称
     */
    private String channel;

    /**
     * 模型名称
     */
    private String model;

    /**
     * 源语言名称
     */
    private String fromLangName;

    /**
     * 源语言ID
     */
    private Integer fromLangId;

    /**
     * 源语言代码
     */
    private String fromLangCode;

    /**
     * 目标语言名称
     */
    private String toLangName;

    /**
     * 目标语言ID
     */
    private Integer toLangId;

    /**
     * 目标语言代码
     */
    private String toLangCode;

    /**
     * 是否启用
     */
    private Boolean enabled;

}
