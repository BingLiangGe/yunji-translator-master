package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@XmlRootElement
@ApiModel(value = "RepairConfigDto", description = "校正配置")
public class RepairConfigDto {

    @ApiModelProperty(value = "原文延迟", notes = "校正结果和字幕结果呈现延迟, 原文延迟")
    private Integer srcTextDelayed;

    @ApiModelProperty(value = "译文延迟", notes = "校正结果和字幕结果呈现延迟, 译文延迟")
    private Integer tgtTextDelayed;

    @ApiModelProperty(value = "识别结果达到多少自动调机翻", notes = "-1: 按句翻译, 字数: ASR 结果达到该字数后立即调用机翻")
    private Integer translateWordNumber;

    @ApiModelProperty(value = "校正后译文是否容许机翻结果修改", notes = "校正后的原文重新机翻后的结果，是否可以更新被校正师修改过的译文。")
    private boolean repairTranslate;

}
