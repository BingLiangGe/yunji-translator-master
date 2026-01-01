package com.yunjivip.cloud.dubbo.dto;


import lombok.Data;
import java.io.Serializable;

/**
 * 应用场景 DTO - 只返回基础信息
 */
@Data
public class ApplicationSceneDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Integer id;


    /** 场景名称，如 “前台” */
    private String sceneName;
}
