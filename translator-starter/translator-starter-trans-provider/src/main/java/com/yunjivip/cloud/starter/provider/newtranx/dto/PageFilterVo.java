package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by tim on 2017/7/3.
 */
@Setter
@Getter
@ApiModel(value = "PageFilterVo", description = "分页搜索请求, 没有排序")
public class PageFilterVo<T> extends PaginationVo {
    @ApiModelProperty("搜索条件")
    private T filter;
}
