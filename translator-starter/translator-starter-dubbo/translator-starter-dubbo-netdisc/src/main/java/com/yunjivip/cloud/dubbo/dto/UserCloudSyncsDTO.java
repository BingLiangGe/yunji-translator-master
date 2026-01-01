package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @Description: 网盘首页列表展示
 * @Author: PX
 * @Date: 2021/9/26 20:13
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserCloudSyncsDTO implements Serializable {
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
