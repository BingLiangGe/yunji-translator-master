package com.yunjivip.cloud.core.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

/**
 * API鉴权信息实体
 *
 * @author: X-TAN
 * @date: 2021-05-01 00:43
 */
@Builder
@Getter
public class ApiAuthEntity implements Serializable {

    /**
     * app业务id
     */
    private final String appBizId;

    /**
     * 使用者唯一标识
     */
    private final String tag;

    /**
     * appId
     */
    private final String appId;

    /**
     * userId
     */
    private final String userId;

    /**
     * regionId
     */
    private final Integer regionId;

    /**
     * ip地址
     */
    private final String ip;

    /**
     * token
     */
    private String token;
}
