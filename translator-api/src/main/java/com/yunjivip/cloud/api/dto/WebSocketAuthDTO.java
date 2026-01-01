package com.yunjivip.cloud.api.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * webscoket连接认证所需参数
 *
 * @author: X-TAN
 * @date: 2021-05-15 16:03
 */
@Data
public class WebSocketAuthDTO implements Serializable {

    /**
     * app业务唯一标识
     */
    @NotBlank(message = "appBizId不能为空")
    private String appBizId;

    /**
     * aes秘文
     */
    @NotBlank(message = "dataStr不能为空")
    private String dataStr;


    @Data
    public static class DataStrDTO {

        /**
         * 客户端传过来的签名串生成时间
         */
        private Long time;

        /**
         * 使用者标识
         */
        private String tag;

        /**
         * 签名串，不可逆的MD5
         */
        private String sign;

    }

}


