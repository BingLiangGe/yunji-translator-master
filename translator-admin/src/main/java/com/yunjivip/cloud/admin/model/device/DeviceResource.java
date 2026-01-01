package com.yunjivip.cloud.admin.model.device;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 设备资源
 * <p>
 * Created by mike on 2025/06/06
 *
 * @see Serializable
 */
@Data
@TableName("t_device_resource")
public class DeviceResource implements Serializable {

    @TableId(type = IdType.AUTO)
    private Long id;

    //渠道id
    private Integer regionId;

    //渠道id
    private String regionName;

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

    //资源状态，0为下架，1为正常上架
    private Integer resourceStatus;

    //排序值
    private Integer sort;

    //语言
    private String lang;

    // App包名
    private String appPackage;

    // 资源版本号
    private Integer version;

    //审核者
    private String authId;

    //审核状态 0=审核中 1=审核成功 2=审核失败
    private Integer authStatus;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
