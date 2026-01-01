package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Description: 查询用户网盘容量信息
 * @Author: PX
 * @Date: 2021/9/28 9:26
 */
@Data
public class CloudUserCapacityQueryDTO implements Serializable {
    /**
     * 三方用户唯一标识
     */
    @NotBlank
    private String userId;

    /**
     * AppID
     */
    private Long appId;
}
