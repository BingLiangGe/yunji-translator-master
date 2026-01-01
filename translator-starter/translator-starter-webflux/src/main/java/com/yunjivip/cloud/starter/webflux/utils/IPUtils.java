package com.yunjivip.cloud.starter.webflux.utils;

import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.server.ServerHttpRequest;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
public class IPUtils {

    public static String getIp(ServerHttpRequest request){

        if(request==null) return null;
        HttpHeaders headers = request.getHeaders();
        String ip=headers.getFirst("x-forwarded-for");

        if(!StringUtils.isNotBlank(ip) && !"unknown".equals(ip)){
            //多次反向代理过后会有多个IP值，第一个IP才是真实IP
            if(ip.indexOf(",")!=-1){
                ip=ip.split(",")[0];
            }
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=headers.getFirst("Proxy-Client-Ip");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=headers.getFirst("WL-Proxy-Client-Ip");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=headers.getFirst("HTTP_CLIENT_IP");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=headers.getFirst("HTTP_X_FORWARDED_FOR");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=headers.getFirst("X-Real-IP");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getRemoteAddress().getAddress().getHostAddress();
        }
        return ip;
    }
}
