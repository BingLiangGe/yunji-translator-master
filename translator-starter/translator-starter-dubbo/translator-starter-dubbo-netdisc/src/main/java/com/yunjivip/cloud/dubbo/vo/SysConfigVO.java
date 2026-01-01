package com.yunjivip.cloud.dubbo.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 系统参数字典信息
 * @Author: PX
 * @Date: 2021/9/22 11:52
 */
@Data
@Builder
public class SysConfigVO implements Serializable {
    /**
     * id
     */
    private Long id;
    /**
     * 参数类型
     */
    private String paramType;
    /**
     * 参数key键
     */
    private String paramKey;
    /**
     * 参数value值
     */
    private String paramValue;
    /**
     * 参数说明
     */
    private String description;
}
