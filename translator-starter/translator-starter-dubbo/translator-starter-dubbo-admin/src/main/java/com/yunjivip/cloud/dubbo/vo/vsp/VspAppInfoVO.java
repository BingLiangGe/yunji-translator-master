package com.yunjivip.cloud.dubbo.vo.vsp;

import lombok.Data;

import java.io.Serializable;

/**
 * VspInfoVO
 *
 * @author: X-TAN
 * @date: 2021-05-25 11:01
 */
@Data
public class VspAppInfoVO implements Serializable {

    /**
     * appId
     */
    private Long appId;

    /**
     * app业务id
     */
    private String appBizId;


    /**
     * 语音服务接入商id
     */
    private Long vspId;

    /**
     * Aes秘钥
     */
    private String appKey;

    /**
     * Aes偏移量秘钥
     */
    private String ivSecretKey;


}
