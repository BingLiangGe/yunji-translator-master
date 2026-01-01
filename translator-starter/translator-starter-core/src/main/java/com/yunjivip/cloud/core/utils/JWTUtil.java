package com.yunjivip.cloud.core.utils;


import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.yunjivip.cloud.core.constants.TokenConstants;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.gateway.token.TokenTools;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class JWTUtil {

    /**
     * 创建JWT-Token
     *
     * @param secretKey 秘钥
     * @param claims     载体
     * @param time      token过期时间
     * @param timeUnit  token过期时间类型
     * @return
     */
    @SneakyThrows
    public static String createJWTToken(String secretKey, Map<String, String> claims, long time, TimeUnit timeUnit) {
        //创建一个32-byte的密匙
        byte[] bytes = MD5.MD5Encode(secretKey).toUpperCase().getBytes(StandardCharsets.UTF_8);
        MACSigner macSigner = new MACSigner(bytes);
        //建立payload 载体

        JWTClaimsSet.Builder builder = new JWTClaimsSet.Builder();
        builder.expirationTime(new Date(System.currentTimeMillis() + getTime(time, timeUnit)));
        if (null != claims && claims.size() > 0) claims.forEach(builder::claim);
        JWTClaimsSet jwtClaimsSet = builder.build();
        //建立签名
        SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), jwtClaimsSet);
        signedJWT.sign(macSigner);
        //生成token
        return signedJWT.serialize();
    }

    /**
     * 校验token的有效性
     */
    @SneakyThrows
    public static void checkToken(String token) {
        SignedJWT jwt;
        try {
            jwt = SignedJWT.parse(token);
        } catch (Exception e) {
            throw new BusinessException(ResponseStatus.UNAUTHORIZED, "无法解析的token");
        }
        //校验是否超时过期
        if (new Date().after(jwt.getJWTClaimsSet().getExpirationTime())) {
            throw new BusinessException(ResponseStatus.UNAUTHORIZED, "token已过期");
        }
    }

    /**
     * 从jwt中获取元素
     *
     * @param token
     * @return
     */
    @SneakyThrows
    public static Object getClaim(String token, String claimName) {
        SignedJWT jwt = SignedJWT.parse(token);
        return jwt.getJWTClaimsSet().getClaim(claimName);
    }

    @SneakyThrows
    public static JWTClaimsSet getClaimSet(String token) {
        SignedJWT jwt = SignedJWT.parse(token);
        return jwt.getJWTClaimsSet();
    }


    /**
     * 换算时间
     *
     * @param time     时间
     * @param timeUnit 时间格式
     * @return 毫秒
     */
    public static long getTime(long time, TimeUnit timeUnit) {
        switch (timeUnit) {
            case DAYS:
                return time * 24 * 60 * 60 * 1000L;
            case HOURS:
                return time * 60 * 60 * 1000L;
            case MINUTES:
                return time * 60 * 1000L;
            case SECONDS:
                return time * 1000L;
            case MILLISECONDS:
                return time;
            default:
                throw new InnerException("传入的日期格式非法");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        //oldToken();
        newToken();
    }

    public static void newToken() throws InterruptedException {
//        String apiKey = "Bm2hgkBEeJ9iKsbO11UaM16592gRYUmi";
//        Map<String, String> claim = new HashMap<>();
//        claim.put("tag", "AiSmart_15118135523");
//        claim.put("userId", "1742129372617818113");
//        claim.put("appId", "10004");
//        claim.put("func", "1");
//        String jwtToken = JWTUtil.createJWTToken(apiKey, claim, TokenConstants.DEFAULT_LOGIN_EXPIRE, TokenConstants.DEFAULT_LOGIN_TIME_UNIT);
//        System.out.println(jwtToken);
//        String token = "23.37.JCHEJBEAHB0OKH2r2BRmrZtDP9BtiMTAwMDQifQ.7tNU1dDk3OCIsImFwcElkIjowNDM2Nzk4NTg3NjA5NywidXNlcklkIjoiMTc4cCI6MTcwNDc5OTUyNCJmdW5jIjoiMSIsImV3MjMwODI2MTcyMzEiLJ9.eyJ0YWciOiI1MTAeyJhbGciOiJIUzI1NiWUtxMiTspkdQsnPomjk";
//        byte[] decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 0);
//        String originToken = new String(decoder, StandardCharsets.UTF_8);
//
//        System.out.println(originToken);
//
//        System.out.println(getClaim(token, "appId"));
//        System.out.println(getClaim(token, "userId"));
//        Thread.sleep(10 * 1000);
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJ0YWciOiIwMjEyMzQwMzk4RjYiLCJmdW5jIjoiMSIsImV4cCI6MTcyMzcyMDY0MywidXNlcklkIjoiMTgwNTA2OTYyMzMwNDQ3ODcyMiIsImFwcElkIjoiMTAwMDcifQ.WcVdHDqKqO2DmSNV7yyR-AstTHDmqzLoqD_BVcqt274";
        checkToken(token);
        System.out.println(JWTUtil.getClaim(token, "appBizId"));
        System.out.println(JWTUtil.getClaim(token, "tag"));
        System.out.println(JWTUtil.getClaim(token, "userId"));
        System.out.println(JWTUtil.getClaim(token, "appId"));
        System.out.println(JWTUtil.getClaim(token, "func"));
    }

    public static void oldToken() throws InterruptedException {
        Map<String, String> map = new HashMap<>();
        map.put("appBizId", "asd");
        map.put("tag", "AiSmart_15118135523");
        map.put("userId", "userId");
        map.put("appId", "appId");
        map.put("func", "1");
        String jwtToken = createJWTToken("123", map, 15, TimeUnit.SECONDS);
        String token = "eyJhbGciOiJIUzI1NiJ9.eyJhcHBCaXpJZCI6InVGSm11YXBTcGViczFiZnJldVN5OVVoZXBHelVMcmZzIiwidGFnIjoiMTIzNCIsImV4cCI6MTYyNTIxMTcxMH0.bZTIYtF1JYk01WVcxGyJrKmBafPxmTg4WpinIsGBbqY";
        System.out.println(jwtToken);
        System.out.println(getClaim(token, "appBizId"));
        System.out.println(getClaim(token, "tag"));
        Thread.sleep(10 * 1000);
        checkToken(jwtToken);
    }
}
