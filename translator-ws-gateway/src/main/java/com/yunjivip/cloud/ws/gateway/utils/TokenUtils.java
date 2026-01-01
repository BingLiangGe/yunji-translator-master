package com.yunjivip.cloud.ws.gateway.utils;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.gateway.token.TokenTools;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;

/**
 * WS服务类
 */
@Slf4j
public class TokenUtils {

    /**
     * @Author junk
     * @Description 解析请求token
     * @Date 2023/12/31  17:17
     **/
    public static String getToken(Session session, String token, String tokenVersion) {
        try {
            if (StringUtils.isBlank(token)) {
                String message = Response.fail(ResponseStatus.UNAUTHORIZED, "token不能为空").toJSONString();
                session.sendText(message);
                session.close();
                log.error("WebSocket连接进入时监听,连接请求token为空,断开连接,{}", message);
                return "";
            }
            //step 1  Decoder token
            String originToken = token;
            byte[] decoder = null;
            if (EmptyUtils.isEmpty(tokenVersion)) {
                decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 1);
                //log.info("WS：老版本动态token开始解析.{}",decoder);
            } else {
                decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 0);
                //log.info("WS：新版本动态token开始解析.{}",decoder);
            }
            if (decoder == null) {
                if (EmptyUtils.isEmpty(tokenVersion)) {
                    //log.info("WS：老版本动态二次token开始解析.{}",decoder);
                    decoder = TokenTools.decoder(token.getBytes(), 1);
                } else {
                    decoder = TokenTools.decoder(token.getBytes(), 0);
                    //log.info("WS：新版本动态二次token开始解析.{}",decoder);
                }
            }
            if (decoder == null) {
                String message = Response.fail(ResponseStatus.UNAUTHORIZED, "token解析失败").toJSONString();
                session.sendText(message);
                session.close();
                log.error("WebSocket连接进入时监听,请求token解析失败,断开连接,{}", message);
                return "";
            }
            originToken = new String(decoder, StandardCharsets.UTF_8);
            originToken = originToken.trim();
            //log.info("解析token完成,传入的token：{},解析的token:{}",token,originToken);
            log.info("WebSocket连接进入时监听,请求传入的Token:{},解析的Token:{}", token, originToken);
            return originToken;
        } catch(Exception e) {
            log.error("解析请求token异常:{},{}", token, tokenVersion, e);
            String message = Response.fail(ResponseStatus.UNAUTHORIZED, "解析请求token异常").toJSONString();
            session.sendText(message);
            session.close();
            return "";
        }
    }


    /**
     * @Author junk
     * @Description 解析请求token
     * @Date 2023/12/31  17:17
     **/
    public static boolean setAttribute(Session session, String tag, String token, String originToken) {
        //step 2 Get token carry information
        try {
            String userId = JWTUtil.getClaim(originToken, "userId").toString();
            String appId = JWTUtil.getClaim(originToken, "appId").toString();
            String func = JWTUtil.getClaim(originToken, "func").toString();
            session.setAttribute("func", func);
            session.setAttribute("appId", appId);
            session.setAttribute("userId", userId);
        } catch(Exception e) {
            try {
                JWTUtil.checkToken(token);
                String appBizId = JWTUtil.getClaim(token, "appBizId").toString();
                tag = StringUtils.isBlank(tag) ? JWTUtil.getClaim(token, "tag").toString() : tag;
                session.setAttribute("tag", tag);
                session.setAttribute("appBizId", appBizId);
                log.info("WebSocket连接进入时监听,连接请求老版本Token连接成功:{}", token);
            } catch(Exception oldE) {
                String message = Response.fail(ResponseStatus.UNAUTHORIZED).toJSONString();
                session.sendText(message);
                session.close();
                log.error("WebSocket连接进入时监听,解析老版本token异常，断开连接,{}", message, oldE);
            }
        }
        String func = session.getFunc();
        if (func == null || !"1".equals(func)) {
            String message = Response.fail(ResponseStatus.UNAUTHORIZED).toJSONString();
            session.sendText(message);
            session.close();
            log.error("WebSocket连接进入时监听,连接请求非法的token,断开连接,{}", message);
            return false;
        }
        return true;
    }
}
