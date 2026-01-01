package com.yunjivip.cloud.core.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import static java.util.stream.Collectors.toList;

/**
 * 分页结果实体
 *
 * @param <T> 分页实体类型
 * @author: X-TAN
 * @date: 2021-04-30 18:43
 */
@Getter
@Setter
public class PageVo<T> implements Serializable {

    /**
     * 查询的数据集合
     */
    private List<T> records;

    /**
     * 总条目
     */
    private long total;

    /**
     * 当前页
     */
    private long page;

    /**
     * 当前页数据大小
     */
    private long pageSize;

    public static <T> PageVo<T> builder(List<T> records, long page, long pageSize, long total) {
        PageVo<T> vo = new PageVo<>();
        vo.setRecords(records);
        vo.setPage(page);
        vo.setPageSize(pageSize);
        vo.setTotal(total);
        return vo;
    }

    public static <T> PageVo<T> empty(long page, long pageSize) {
        PageVo<T> vo = new PageVo<>();
        vo.setRecords(new ArrayList<>());
        vo.setPage(page);
        vo.setPageSize(pageSize);
        vo.setTotal(0);
        return vo;
    }

    public <R> PageVo<R> convert(Function<? super T, ? extends R> mapper) {
        List<R> collect = this.getRecords().stream().map(mapper).collect(toList());
        return PageVo.<R>builder(collect, this.page, this.pageSize, this.total);
    }
}
