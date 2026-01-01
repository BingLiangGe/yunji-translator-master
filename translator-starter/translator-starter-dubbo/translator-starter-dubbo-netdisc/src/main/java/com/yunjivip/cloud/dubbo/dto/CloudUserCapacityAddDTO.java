package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/22 14:00
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CloudUserCapacityAddDTO implements Serializable {
    /**
     * 三方用户唯一标识
     */
    private String userId;
    /**
     * appid 来源
     */
    private Long appId;
    /**
     * 已用容量(单位byte)
     */
    private Long haveUsedCapacity;
    /**
     * 可用容量(单位byte)
     */
    private Long usableCapacity;
    /**
     * 总容量(单位byte)
     */
    private Long totalCapacity;
}
