package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Description: 分页查询用户录音转写同步记录列表
 * @Author: PX
 * @Date: 2021/9/26 19:26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudTransAsyncTaskPageDTO implements Serializable {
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
}
