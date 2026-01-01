package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotNull;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

/**
 * PaginationVo
 *
 * @author wangweibin
 * @date 2018/4/26
 */

@Setter
@Getter
@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
@ApiModel(value = "PaginationVo", description = "分页")
public class PaginationVo {
    @NotNull(message = "每页记录数不能为空")
    @ApiModelProperty(value = "每页记录数", example = "10", required = true)
    private Integer pageSize;

    @NotNull(message = "页码不能为空")
    @ApiModelProperty(value = "页号 从 1 开始", example = "1", required = true)
    private Integer pageNumber;
}
