package com.yunjivip.cloud.starter.provider.basic.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * ws 数据绑定
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Data
@Accessors(chain = true)
public class SubscriberBindDto {

    @ApiModelProperty("seq，代表一个唯一请求")
    protected String seq;

    @ApiModelProperty("sid，代表一句话")
    protected String sid;

    /**
     * @see com.yunjivip.cloud.core.enums.TranslationModeEnum
     */
    protected String mode;

    /**
     * @see com.yunjivip.cloud.core.enums.WsApiCodeEnum
     */
    @ApiModelProperty("请求业务")
    protected String action;

}
