package com.yunjivip.cloud.auth.controller;

import com.yunjivip.cloud.auth.dto.PhoneLoginDTO;
import com.yunjivip.cloud.auth.dto.UsernameLoginDTO;
import com.yunjivip.cloud.auth.property.TokenProperty;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserDubboService;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import com.yunjivip.cloud.starter.utils.IPUtils;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequestMapping("/user")
@RestController
public class AuthController {

    @Resource
    private TokenProperty tokenProperty;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    @DubboReference
    private CloudUserDubboService cloudUserDubboService;
    @DubboReference
    private CloudAppInfoDubboService cloudUserAppInfoDubboService;

    /**
     * 用户名/邮箱，密码登录
     */
    @PostMapping("/login")
    public Response<TokenVo> userLogin(@RequestBody UsernameLoginDTO loginDTO, HttpServletRequest request) {
        try {
            CloudUserPO userPO = cloudUserDubboService.loadUserByUsername(loginDTO.getUsername(), loginDTO.getAppId());
            if (userPO == null) {
                return Response.fail(ResponseStatus.USER_NOT_FOUND);
            }
            if (!StringUtils.equals(loginDTO.getPassword(), userPO.getPassword())) {
                return Response.fail(ResponseStatus.USER_LOGIN_PASSWORD_FAIL);
            }
            CloudAppInfoPO app = cloudUserAppInfoDubboService.loadUserAppInfoById(userPO.getId(), loginDTO.getAppId());
            if (app == null) {
                return Response.fail(ResponseStatus.NOT_FOUND);
            }
            String token = getToken(userPO, app);
            cloudUserDubboService.refreshUserLoginById(userPO.getId(), IPUtils.getIp(request));
            return Response.ok(TokenVo.initToken(token, JWTUtil.getTime(tokenProperty.getExpire(), TimeUnit.DAYS)));
        } catch(Exception e) {
            log.error("用户名/邮箱，密码登录异常:{}", loginDTO, e);
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 手机验证码登录
     */
    @PostMapping("/phone/login")
    public Response<TokenVo> phoneLogin(@RequestBody PhoneLoginDTO loginDTO, HttpServletRequest request) {
        CloudUserPO userPO = cloudUserDubboService.loadUserByPhone(loginDTO.getPhone(), loginDTO.getAppId());
        if (userPO == null) {
            return Response.fail(ResponseStatus.USER_NOT_FOUND);
        }
        CloudAppInfoPO app = cloudUserAppInfoDubboService.loadUserAppInfoById(userPO.getId(), loginDTO.getAppId());
        if (app == null) {
            return Response.fail(ResponseStatus.NOT_FOUND);
        }
        Object o = redisTemplate.opsForValue().get(String.format("%s:%s:%s", RedisPrefixKey.USER_LOGIN_VERIFY_CODE, userPO.getId(), app.getId()));
        if (o == null) {
            return Response.fail(ResponseStatus.VERIFY_CODE_EXPIRE);
        }
        if (!StringUtils.equals(loginDTO.getVerifyCode(), (String) o)) {
            return Response.fail(ResponseStatus.VERIFY_CODE_FAIL);
        }
        String token = getToken(userPO, app);
        cloudUserDubboService.refreshUserLoginById(userPO.getId(), IPUtils.getIp(request));
        return Response.ok(TokenVo.initToken(token, JWTUtil.getTime(tokenProperty.getExpire(), TimeUnit.DAYS)));
    }

    /**
     * 用户登出
     */
    @PostMapping("/logout")
    public Response<Boolean> userLogout(HttpServletRequest request) {
        String token = request.getHeader("token");
        if (StringUtils.isBlank(token)) {
            return Response.fail(ResponseStatus.UNAUTHORIZED);
        }
        Long userId = Long.valueOf(JWTUtil.getClaim(token, "userId").toString());
        Long appId = Long.valueOf(JWTUtil.getClaim(token, "appId").toString());
        redisTemplate.delete(String.format("%s:%s:%s", RedisPrefixKey.USER_LOGIN_AUTH_TOKEN, userId, appId));
        cloudUserDubboService.refreshUserLogoutById(userId);
        return Response.ok();
    }

    /**
     * 获取token并添加额外的信息到token中
     */
    private String getToken(CloudUserPO userPO, CloudAppInfoPO appInfoPO) {
        Map<String, String> claims = new HashMap<>();
        claims.put("tag", String.valueOf(userPO.getUsername()));
        claims.put("phone", userPO.getPhone());
        claims.put("appId", String.valueOf(appInfoPO.getId()));
        claims.put("userId", String.valueOf(userPO.getId()));
        String jwtToken = JWTUtil.createJWTToken(appInfoPO.getApiKey(), claims, tokenProperty.getExpire(), TimeUnit.DAYS);
        redisTemplate.opsForValue().set(String.format("%s:%s:%s", RedisPrefixKey.USER_LOGIN_AUTH_TOKEN, userPO.getId(), appInfoPO.getId()), jwtToken, tokenProperty.getExpire(), TimeUnit.DAYS);
        return jwtToken;
    }

}
