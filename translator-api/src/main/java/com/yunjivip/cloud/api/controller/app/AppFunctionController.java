package com.yunjivip.cloud.api.controller.app;

import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.constants.TokenConstants;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppFunctionDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserDubboService;
import com.yunjivip.cloud.dubbo.vo.auth.AuthVo;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import com.yunjivip.cloud.starter.webflux.utils.TokenUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@RequestMapping("/app/func")
@RestController
public class AppFunctionController {

    @DubboReference
    private CloudAppFunctionDubboService cloudAppFunctionDubboService;

    @DubboReference
    private CloudAppInfoDubboService cloudAppInfoDubboService;

    @DubboReference
    private CloudUserDubboService cloudUserDubboService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 返回app 功能列表
     *
     * @return
     */
    @GetMapping("/list")
    public Response<AuthVo> getFunction(ServerHttpRequest request) {
        ApiAuthEntity authEntity = TokenUtils.getAuthEntity(request);
        if (authEntity == null) {
            return Response.fail(ResponseStatus.UNAUTHORIZED);
        }
        //校验是否过期
        boolean expire = cloudUserDubboService.userIsExpireById(Long.valueOf(authEntity.getUserId()));
        if (!expire) {
            return Response.fail(ResponseStatus.USER_INVALIDATION_FAIL);
        }
        CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.loadAppInfoById(Long.valueOf(authEntity.getAppId()));
        if (cloudAppInfoPO == null) {
            return Response.fail(ResponseStatus.UNAUTHORIZED);
        }
        List<CloudAppFunctionVO> appFunctions = cloudAppFunctionDubboService.getCurrentAppFunctionByAppid(Long.valueOf(authEntity.getAppId()));
        //获取五大模块的Token数据
        Map<String, String> claim = new HashMap<>();
        claim.put("appId", authEntity.getAppId());
        claim.put("tag", authEntity.getTag());
        claim.put("userId", authEntity.getUserId());
        claim.put("func", "1");
        String jwtToken = JWTUtil.createJWTToken(cloudAppInfoPO.getApiKey(), claim, TokenConstants.DEFAULT_LOGIN_EXPIRE, TokenConstants.DEFAULT_LOGIN_TIME_UNIT);
        redisTemplate.opsForValue().set(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN, cloudAppInfoPO.getId(), authEntity.getUserId())
                , jwtToken
                , TokenConstants.DEFAULT_LOGIN_EXPIRE
                , TokenConstants.DEFAULT_LOGIN_TIME_UNIT);
        TokenVo tokenVo = TokenVo.initToken(jwtToken, JWTUtil.getTime(TokenConstants.DEFAULT_LOGIN_EXPIRE, TokenConstants.DEFAULT_LOGIN_TIME_UNIT));
        return Response.ok(AuthVo.initAuth(tokenVo, appFunctions));
    }
}
