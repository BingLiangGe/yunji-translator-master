package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 添加语音速记实体类
 *
 * @author: X-TAN
 * @date: 2021-06-30 15:33
 */
@Data
public class PhoneticShorthandAddDTO {

    /**
     * 记录名称
     */
    @NotBlank(message = "名称不能为空")
    private String recordName;

    /**
     * 音频的oss地址
     */
    @NotBlank(message = "音频的访问地址不能为空")
    private String voiceOssUrl;

    /**
     * 文本的oss地址
     */
    @NotBlank(message = "文本的访问地址不能为空")
    private String txtOssUrl;

    /**
     * 音频的osskey
     */
    @NotBlank(message = "音频的key不能为空")
    private String voiceOssKey;

    /**
     * 文本的osskey
     */
    @NotBlank(message = "文本的key不能为空")
    private String txtOssKey;

    /**
     * 音频时长（秒）
     */
    @NotNull(message = "音频时长不能为空")
    @Min(value = 1, message = "音频时长不能小于15秒")
    private Integer voiceTime;

    /**
     * 音频大小（KB）
     */
    @NotNull(message = "音频大小不能为空")
    @Min(value = 1, message = "音频大小不满1KB按照1KB计算")
    private Integer voiceSize;

    /**
     * 文本大小（KB）
     */
    @NotNull(message = "文本大小不能为空")
    @Min(value = 1, message = "文本大小不满1KB按照1KB计算")
    private Integer txtSize;

    /**
     * 语言id
     */
    @NotNull(message = "语言id不能为空")
    @Min(value = 1, message = "语言id不合法")
    private Integer langId;

}
