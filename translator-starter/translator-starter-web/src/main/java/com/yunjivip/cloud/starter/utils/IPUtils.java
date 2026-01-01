package com.yunjivip.cloud.starter.utils;

import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
public class IPUtils {

    public static String getIp(HttpServletRequest request){

        if(request==null) return null;

        String ip=request.getHeader("x-forwarded-for");

        if(!StringUtils.isNotBlank(ip) && !"unknown".equals(ip)){
            //多次反向代理过后会有多个IP值，第一个IP才是真实IP
            if(ip.indexOf(",")!=-1){
                ip=ip.split(",")[0];
            }
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getHeader("Proxy-Client-Ip");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getHeader("WL-Proxy-Client-Ip");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getHeader("HTTP_CLIENT_IP");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if(StringUtils.isBlank(ip) || "unknown".equalsIgnoreCase(ip)){
            ip=request.getRemoteAddr();
        }
        return ip;
    }
}
