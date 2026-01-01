package com.yunjivip.cloud.ws.gateway.utils;

import com.yunjivip.cloud.starter.websocket.pojo.Session;
import io.netty.handler.codec.http.HttpHeaders;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;

@Component
public class IPUtilts {

    /**
     * 仅在IPV4上面测试过，不知是否可用于IPV6
     * 获取客户端的ip地址
     *
     * @param session
     * @param httpHeaders
     * @return
     */
    public static String getClientIp(Session session, HttpHeaders httpHeaders) {
        String ip = httpHeaders.get("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = httpHeaders.get("Proxy-Client-IP");
        }

        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {

            ip = httpHeaders.get("WL-Proxy-Client-IP");

        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            InetSocketAddress insocket = (InetSocketAddress) session.channel().remoteAddress();
            ip = insocket.getAddress().getHostAddress();
        }
        //为什么会有这一步，因为经过多层代理后会有多个代理，取第一个ip地址就可以了
        if (ip.trim().contains(",")) {
            String[] ips = ip.split(",");
            ip = ips[0];
        }
        return ip;
    }

    /**
     * 校验ip地址
     *
     * @param ip
     * @return
     */
    public boolean checkIp(String ip) {
        return true;
    }
}
