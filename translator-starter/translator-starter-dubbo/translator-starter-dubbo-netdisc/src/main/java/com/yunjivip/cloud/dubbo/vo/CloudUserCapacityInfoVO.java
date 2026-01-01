package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;
import java.io.Serializable;

/**
 * @Description: 查询用户网盘容量详情
 * @Author: PX
 * @Date: 2021/9/18 17:30
 */
@Data
public class CloudUserCapacityInfoVO implements Serializable {
    /**
     * 主键id
     */
    private Long id;
    /**
     * 三方用户唯一标识
     */
    private String userId;
    /**
     * appId 来源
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

    public CloudUserCapacityInfoVO(String userId, Long appId, Long haveUsedCapacity, Long usableCapacity, Long totalCapacity) {
        this.userId = userId;
        this.appId = appId;
        this.haveUsedCapacity = haveUsedCapacity;
        this.usableCapacity = usableCapacity;
        this.totalCapacity = totalCapacity;
    }

    public CloudUserCapacityInfoVO() {
    }
}
