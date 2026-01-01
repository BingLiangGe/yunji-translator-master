package com.yunjivip.cloud.starter.provider.iflytek.dto;

import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberInitDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 科大讯飞初始化对象
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class IflytekSubscriberInitDto extends SubscriberInitDto {

    @ApiModelProperty("appId")
    private String appId;

    @ApiModelProperty("apiKey")
    private String apiKey;

    @ApiModelProperty("apiSecret")
    private String apiSecret;

}
