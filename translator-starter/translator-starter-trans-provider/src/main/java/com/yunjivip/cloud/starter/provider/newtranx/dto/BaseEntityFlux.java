package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModelProperty;
import javax.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@MappedSuperclass
public class BaseEntityFlux extends IdEntity {

    /// 服务使用量
    @ApiModelProperty(value = "会议次数")
    private Long elapseSize;

    @ApiModelProperty(value = "会议使用时长")
    private Long elapseDuration;

    @ApiModelProperty(value = "识别(句)")
    private Long elapseAsrSize;

    @ApiModelProperty(value = "识别(字)")
    private Long elapseAsrWordSize;

    @ApiModelProperty(value = "翻译(字)")
    private Long elapseMtSize;

    @ApiModelProperty(value = "合成(句)")
    private Long elapseTtsSize;
}
