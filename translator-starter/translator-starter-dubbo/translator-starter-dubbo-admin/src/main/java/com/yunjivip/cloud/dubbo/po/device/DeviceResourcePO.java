package com.yunjivip.cloud.dubbo.po.device;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备资源PO
 * <p>
 * Created by mike on 2025/06/06
 *
 * @see Serializable
 */
@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DeviceResourcePO implements Serializable {

    private Long id;

    //渠道id
    private Integer regionId;

    //资源标题
    private String title;

    //资源地址
    private String url;

    //点击跳转地址
    private String jumpUrl;

    //资源类型 1=图片 2=视频 3=音频 4=apk
    private Integer type;

    //资源描述
    private String depict;

    //首页标识
    private Integer homeTag;

    //语言
    private String lang;

    // App包名
    private String appPackage;

    // 资源版本号
    private Integer version;

    //排序值
    private Integer sort;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
