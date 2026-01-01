package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Description: 分页查询用户网盘文件同步记录列表
 * @Author: PX
 * @Date: 2021/9/26 20:53
 */
@Data
public class CloudFileSyncPageDTO implements Serializable {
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

    /**
     * 搜索关键词：文件名
     */
    private String keyword;

    /**
     * 三方用户唯一标识
     */
    @NotBlank
    private String userId;

    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    private Integer model;

    /**
     * AppID
     */
    private Long appId;

    /**
     * 操作类型：1功能，2导出同步
     */
    private Integer type;

    /**
     * 文件类型，1：文档，2：音频
     */
    private Integer fileType;
}
