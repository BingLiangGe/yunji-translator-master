package com.yunjivip.cloud.dubbo.po.business;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 语音速记
 *
 * @author: X-TAN
 * @date: 2021-06-29 18:26
 */
@Data
public class PhoneticShorthandPO implements Serializable {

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
     * 音频的oss地址
     */
    private String voiceOssUrl;

    /**
     * 文本的oss地址
     */
    private String txtOssUrl;

    /**
     * 音频的osskey
     */
    private String voiceOssKey;

    /**
     * 文本的osskey
     */
    private String txtOssKey;

    /**
     * 音频时长（秒）
     */
    private Integer voiceTime;

    /**
     * 音频大小（KB）
     */
    private Integer voiceSize;

    /**
     * 文本大小（KB）
     */
    private Integer txtSize;

    /**
     * 语言id
     */
    private Integer langId;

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
