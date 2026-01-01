package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 设备信息
 * @Author: PX
 * @Date: 2021/9/23 9:28
 */
@Data
public class TransDeviceVO implements Serializable {
    /**
     * 设备id
     */
    private Long id;
    /**
     * 设备唯一标识
     */
    private String tag;
    /**
     * 设备类型id
     */
    private Integer deviceTypeId;
    /**
     * 设备类型
     */
    private String deviceType;

    /**
     * 设备渠道
     */
    private Integer regionId;
}
