package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 分页查询用户录音转写子任务列表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransAsyncSubPageDTO implements Serializable {

    /**
     * 录音转写记录id
     */
    @NotNull
    private Long id;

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
     * 排序规则 asc正序，默认倒序排
     */
    private String sortRule;

    /**
     * 搜索排序条件，1：按同步创建时间，2：按文件大小
     */
    private int sortType;
}
