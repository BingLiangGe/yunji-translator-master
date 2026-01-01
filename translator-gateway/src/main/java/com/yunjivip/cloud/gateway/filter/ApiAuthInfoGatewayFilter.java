package com.yunjivip.cloud.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.constants.AuthConstants;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.gateway.property.IgnoreProperties;
import com.yunjivip.cloud.gateway.token.TokenTools;
import com.yunjivip.cloud.gateway.token.TokenToolsJavaUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * 身份校验过滤器
 *
 * @author: X-TAN
 * @date: 2021-04-30 23:35
 */
@Slf4j
@Component
public class ApiAuthInfoGatewayFilter extends AbstractGatewayFilterFactory<Object> {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private IgnoreProperties ignoreProperties;

    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            ServerHttpResponse response = exchange.getResponse();
            String path = request.getURI().getPath();
            for (String patternUrl : ignoreProperties.getUrls()) {
                if (PATH_MATCHER.match(patternUrl, path)) {
                    log.error("当前请求的url:{}, method:{}", request.getURI().getPath(), request.getMethodValue());
                    return chain.filter(exchange);
                }
            }

            String token = request.getHeaders().getFirst("token");
            String tokenVersion = request.getHeaders().getFirst("tokenVersion");
            if (StringUtils.isBlank(token)) {
                log.error("请求的token是空返回未授权");
                return response.writeWith(Flux.just(noAuth(response)));
            }

            // 2. 验证用户是否已登陆,未登录返回未授权
            String originToken = null;
            try {
                if (path.equals("/api/app/func/list")) {
                    if (!validationUserToken(token)) {
                        log.error("验证用户是否已登陆失败:{},{}", path, token);
                        return response.writeWith(Flux.just(noAuth(response)));
                    }
                } else {
                    byte[] decoder;
                    token = token.trim();
                    if (StrUtil.equals(System.getenv("DEBUG"), "true")) {
                        decoder = TokenToolsJavaUtils.decode(token).getBytes(StandardCharsets.UTF_8);
                    } else {
                        if (EmptyUtils.isEmpty(tokenVersion)) {
                            decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 1);
                        } else {
                            decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 0);
                        }
                    }
                    if (decoder == null) {
                        log.error("动态token开始解析为空:{},{}", tokenVersion, token);
                        return response.writeWith(Flux.just(noAuth(response)));
                    }
                    originToken = new String(decoder, StandardCharsets.UTF_8);
                    if (!validationSdkToken(originToken)) {
                        log.error("解析完毕原始失败:{},{}", token, originToken);
                        //return response.writeWith(Flux.just(noAuth(response)));
                    }
                }
            } catch (Exception e) {
                log.error("验证用户是否已登陆异常:{},{}", path, token, e);
                return response.writeWith(Flux.just(noAuth(response)));
            }

            // 3. 可以将必要信息通过header传递给后面的服务（包括上面步骤获得的用户信息，例如用户id可以通过下面的head传递给需要的微服务）
            originToken = originToken.trim();
            String ip = getIp(request);
            String version = request.getHeaders().getFirst("version");
            String tag = (String) JWTUtil.getClaim(originToken, "tag");
            String appId = (String) JWTUtil.getClaim(originToken, "appId");
            String userId = (String) JWTUtil.getClaim(originToken, "userId");
            String regionId = (String) JWTUtil.getClaim(originToken, "regionId");
            log.info("解析出来的数据,appId：{},userId：{},regionId: {},tag：{},IP:{},version:{},Token：{}", appId, userId, regionId, tag, ip,version,originToken);
            ServerHttpRequest host = exchange.getRequest().mutate()
                    .header(AuthConstants.IP, ip)
                    .header(AuthConstants.VERSION, version)
                    .header(AuthConstants.TOKEN, originToken)
                    .header(AuthConstants.API_APP_TAG_HEADER, tag)
                    .header(AuthConstants.API_APP_ID_HEADER, appId)
                    .header(AuthConstants.API_APP_USER_ID_HEADER, userId)
                    .header(AuthConstants.API_APP_REGION_ID_HEADER, regionId)
                    .build();
            ServerWebExchange build = exchange.mutate().request(host).build();
            exchange.getAttributes().put("StartTime", System.currentTimeMillis());
            return chain.filter(build).then(Mono.fromRunnable(() -> {
                Long startTime = exchange.getAttribute("StartTime");
                if (startTime != null) {
                    long diff =  (System.currentTimeMillis() - startTime)/1000;
                    if(diff > 5){
                        log.error("当前请求的url:{}, 耗时超时:{}/ms", request.getURI().getPath(),diff);
                    }
                }
            }));
        };
    }

    /**
     * 获取ip地址
     * @param request 请求
     * @return
     */
    private String getIp(ServerHttpRequest request) {
        InetSocketAddress remoteAddress = request.getRemoteAddress();
        if (null != remoteAddress) {
            return remoteAddress.getHostString();
        }
        return null;
    }

    /**
     * 返回未授权
     *
     * @param response 请求
     * @return
     */
    private DataBuffer noAuth(ServerHttpResponse response) {
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        return response.bufferFactory().wrap(JSON.toJSONString(Response.fail(ResponseStatus.UNAUTHORIZED.value(), ResponseStatus.UNAUTHORIZED.reasonZh())).getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 用于校验用户Token
     *
     * @param userToken
     * @return
     */
    private boolean validationUserToken(String userToken) {
        String appId = JWTUtil.getClaim(userToken, "appId").toString();
        String userId = JWTUtil.getClaim(userToken, "userId").toString();
        String cacheToken = (String) redisTemplate.opsForValue().get(String.format("%s:%s:%s", RedisPrefixKey.USER_LOGIN_AUTH_TOKEN, userId, appId));
        //验证token是否失效或者不匹配
        if (StringUtils.isBlank(cacheToken) || !userToken.equals(cacheToken)) {
            return false;
        }
        //刷新token 时效性
        /*redisTemplate.opsForValue().set(String.format("%s:%s:%s",RedisPrefixKey.USER_LOGIN_AUTH_TOKEN,userId,appId),userToken
                , TokenConstants.DEFAULT_LOGIN_EXPIRE
                ,TokenConstants.DEFAULT_LOGIN_TIME_UNIT);*/
        return true;
    }

    /**
    * @Author yang
    * @Description 用于校验SdkToken
    * @Date 2022/11/13  9:50 PM
    **/
    private boolean validationSdkToken(String sdkToken) {
        if (StringUtils.isBlank(sdkToken)) {
            log.error("校验SdkToken失败，传入的token 为空");
            return false;
        }
        String appId = JWTUtil.getClaim(sdkToken, "appId").toString();
        String userId = JWTUtil.getClaim(sdkToken, "userId").toString();
        String cacheToken = (String) redisTemplate.opsForValue().get(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN, appId, userId));
        //由于ARM架构中的动态token在解析时有时会在后面携带一些位置的字符，所以这里增加一步做额外处理
        if (StringUtils.isNotBlank(cacheToken) && sdkToken.length() > cacheToken.length()) {
            String excess = sdkToken.substring(cacheToken.length(), sdkToken.length());
            sdkToken = sdkToken.replace(excess, "");
        }
        if (!StringUtils.isBlank(cacheToken) && StringUtils.equals(cacheToken.trim(), sdkToken.trim())) {
            return true;
        }
        //刷新token 时效性
        /*redisTemplate.opsForValue().set(String.format("%s:%s:%s",RedisPrefixKey.APP_AUTH_TOKEN,appId,userId),sdkToken
                , TokenConstants.DEFAULT_LOGIN_EXPIRE
                ,TokenConstants.DEFAULT_LOGIN_TIME_UNIT);*/
        //验证token是否失效或者不匹配
        log.error("缓存中存入的Token验证失败:{}",cacheToken);
        return false;
    }

    public static void main(String[] args) {
//        String token="eyJhbGciOiJIUzI1NiJ9.eyJ0YWciOiIyMDIwMDQxMDAwMDAwMDkiLCJmdW5jIjoiMSIsImV4cCI6MTYzNDYxMTA3MCwidXNlcklkIjoiMTQ0MzE1MTEzMzQ1MzQyNjY4OSIsImFwcElkIjoiMTAwMDEifQ.-aJvCMOofeAayWeEZWmMkzU_OHV3e-qTB_y8nFZXy9I";
//        Object appId = JWTUtil.getClaim(token, "appId");
//        Object userId = JWTUtil.getClaim(token, "userId");
//        System.out.println(appId+"============="+userId);
    }
}
