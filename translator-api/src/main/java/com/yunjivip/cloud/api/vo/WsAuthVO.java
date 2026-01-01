package com.yunjivip.cloud.api.vo;

import lombok.Data;

/**
 * ws连接认证授权信息返回实体
 *
 * @author: X-TAN
 * @date: 2021-05-15 18:01
 */
@Data
public class WsAuthVO {

    /**
     * 返回的token
     */
    private String token;

    /**
     * token的过期时间
     */
    private Long expire;

    public static WsAuthVO init(String token, Long expire) {
        WsAuthVO wsAuthVO = new WsAuthVO();
        wsAuthVO.setToken(token);
        wsAuthVO.setExpire(expire);
        return wsAuthVO;
    }

}
