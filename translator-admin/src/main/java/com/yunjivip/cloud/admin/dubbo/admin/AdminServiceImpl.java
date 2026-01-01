package com.yunjivip.cloud.admin.dubbo.admin;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.admin.property.AdminProperties;
import com.yunjivip.cloud.admin.service.admin.AdminService;
import com.yunjivip.cloud.core.constants.AdminConstants;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.dubbo.service.admin.AdminDubboService;
import com.yunjivip.cloud.dubbo.vo.admin.AdminTokenVo;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * AdminServiceImpl 管理员服务实现类
 * <p>
 * Created by mike on 2024/11/10
 *
 * @see AdminService
 * @see AdminDubboService
 */
@Service
@DubboService(interfaceClass = AdminDubboService.class)
public class AdminServiceImpl implements AdminService, AdminDubboService {

    @Autowired
    private AdminProperties adminProperties;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private String tokenKey(Long appId, String username) {
        return AdminConstants.TOKEN_KEY_PREFIX + appId + ":" + username;
    }

    @Override
    public AdminTokenVo createToken(Long appId, String username, String password) {
        if (!Objects.equals(AdminProperties.APP_ID, appId)) {
            throw new BusinessException(ResponseStatus.BAD_REQUEST, "appId错误");
        }
        String pwd = adminProperties.getAccount().get(username);
        if (StrUtil.isBlankOrUndefined(pwd) || !Objects.equals(pwd, password)) {
            throw new BusinessException(ResponseStatus.UNAUTHORIZED, "用户名或密码错误");
        }
        Map<String, String> claim = new HashMap<>();
        claim.put("appId", appId.toString());
        claim.put("username", username);
        String jwtToken = JWTUtil.createJWTToken(adminProperties.getAppKey(), claim,
                adminProperties.getTokenExpireDays(), TimeUnit.DAYS);
        Long expiresIn = Convert.toLong(JWTUtil.getClaim(jwtToken, "exp"));

        redisTemplate.opsForValue().set(tokenKey(appId, username), jwtToken,
                adminProperties.getTokenExpireDays(), TimeUnit.DAYS);
        return AdminTokenVo.builder()
                .appId(appId)
                .username(username)
                .token(jwtToken)
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public AdminTokenVo tokenInfo(String token) {
        JWTUtil.checkToken(token);
        Long appId = Convert.toLong(JWTUtil.getClaim(token, "appId"));
        String username = Convert.toStr(JWTUtil.getClaim(token, "username"));
        String cacheToken = redisTemplate.opsForValue().get(tokenKey(appId, username));
        if (!StrUtil.equals(cacheToken, token)) {
            throw new BusinessException(ResponseStatus.UNAUTHORIZED, "Token expired");
        }
        Long expiresIn = Convert.toLong(JWTUtil.getClaim(token, "exp"));
        return AdminTokenVo.builder()
                .appId(appId)
                .username(username)
                .expiresIn(expiresIn)
                .build();
    }

    @Override
    public void logout(String token) {
        AdminTokenVo tokenInfo = tokenInfo(token);
        redisTemplate.delete(tokenKey(tokenInfo.getAppId(), tokenInfo.getUsername()));
    }
}
