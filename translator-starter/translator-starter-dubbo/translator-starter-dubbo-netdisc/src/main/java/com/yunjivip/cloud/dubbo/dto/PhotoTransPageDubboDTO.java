package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 拍照翻译
 * @author cyr
 * @date 2021/8/9
 */
@Data
public class PhotoTransPageDubboDTO implements Serializable {

    /**
     * 页
     */
    private long page;

    /**
     *
     */
    private long pageSize;

    /**
     * 用户唯一标识
     */
    private String userId;
}