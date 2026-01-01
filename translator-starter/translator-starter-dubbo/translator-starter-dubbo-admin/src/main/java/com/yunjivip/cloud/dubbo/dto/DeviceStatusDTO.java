package com.yunjivip.cloud.dubbo.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;


/**
 * 设备状态查询结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeviceStatusDTO implements Serializable {
    /** 当前查询的设备序列号 */
    private String deviceId;
    /** 是否为主机（true: 主机；false: 从机） */
    private boolean master;
    /** 数据库中对应的 status（1=已绑定，0=未绑定） */
    private Integer status;
    /** 是否已绑定（true: 已绑定；false: 未绑定），等价于 status==1 */
    private boolean bound;
    /** 主机已绑定的子机列表，仅当 master=true 且 bound=true 时返回 */
    private List<String> slaveDeviceIds;
    /** 从机所属的主机设备号，仅当 master=false 且 bound=true 时返回 */
    private String masterDeviceId;
}
