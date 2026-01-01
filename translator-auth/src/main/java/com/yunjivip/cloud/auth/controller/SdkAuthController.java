package com.yunjivip.cloud.auth.controller;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.nimbusds.jwt.JWTClaimsSet;
import com.yunjivip.cloud.auth.dto.SdkAuthDTO;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.constants.TokenConstants;
import com.yunjivip.cloud.core.enums.ApiVersionEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsUseSceneEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.AuthCache;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.dubbo.po.user.CloudAppInfoPO;
import com.yunjivip.cloud.dubbo.po.user.CloudUserPO;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppFunctionDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.CloudUserDubboService;
import com.yunjivip.cloud.dubbo.service.config.RegionConfigDubboService;
import com.yunjivip.cloud.dubbo.vo.auth.AuthVo;
import com.yunjivip.cloud.dubbo.vo.auth.RefreshTokenDTO;
import com.yunjivip.cloud.dubbo.vo.auth.TokenVo;
import com.yunjivip.cloud.dubbo.vo.user.CloudAppFunctionVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@RequestMapping("/sdk")
@RestController
public class SdkAuthController {

    @DubboReference
    private CloudAppInfoDubboService cloudAppInfoDubboService;

    @DubboReference
    private CloudUserDubboService cloudUserDubboService;

    @DubboReference
    private CloudAppFunctionDubboService cloudAppFunctionDubboService;

    @DubboReference
    private DeviceDubboService deviceDubboService;

    @DubboReference
    private RegionConfigDubboService regionConfigDubboService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * SDK鉴权接口
     *
     * @param sdkAuthDTO
     * @param request
     * @return
     */
    @PostMapping("/sign")
    public Response<AuthVo> sdkAuthentication(@RequestBody SdkAuthDTO sdkAuthDTO) {
        try {
            //第一步，验证APP 是否存在
            CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.loadAppInfoById(sdkAuthDTO.getAppId());
            if (cloudAppInfoPO == null) {
                return Response.fail(ResponseStatus.APP_INFO_NOT_FOUND);
            }
            //验证app授权过期时间
            if (cloudAppInfoPO.getExpireTime() != null && cloudAppInfoPO.getExpireTime().isBefore(LocalDateTime.now())) {
                return Response.fail(ResponseStatus.APPLICATION_AUTHORIZATION_EXPIRE);
            }
            String appId = String.valueOf(cloudAppInfoPO.getId());
            StringBuffer sb = new StringBuffer(appId);
            sb.append(sdkAuthDTO.getSalt()).append(sdkAuthDTO.getTag()).append(cloudAppInfoPO.getApiKey());
            String validMd5 = MD5.MD5Encode(sb.toString());
            //第二步，校验签名
            if (!validMd5.equals(sdkAuthDTO.getSign())) {
                log.error("SDK鉴权接口失败,用户签名:{},系统签名:{}", sdkAuthDTO.getSign(), validMd5);
                return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
            }
            CloudUserPO userPO = existAndUpsertUser(sdkAuthDTO.getTag(), cloudAppInfoPO.getId());
            if (userPO == null) {
                return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
            }
            //第三步，获取设备信息
            DeviceVo deviceVo = deviceDubboService.getByDeviceTag(sdkAuthDTO.getTag());
            if (deviceVo == null || !deviceVo.isActiveUse()) {
                return Response.fail(ResponseStatus.DEVICE_NOT_ACTIVATED);
            }
            //第四步，构建token信息
            Map<String, String> claim = new HashMap<>();
            claim.put("tag", sdkAuthDTO.getTag());
            claim.put("regionId", Convert.toStr(deviceVo.getRegionId()));
            claim.put("userId", String.valueOf(userPO.getId()));
            claim.put("appId", String.valueOf(sdkAuthDTO.getAppId()));
            claim.put("func", "1");
            if (StringUtils.isNotBlank(sdkAuthDTO.getScene())) {
                claim.put("scene", sdkAuthDTO.getScene());
            }
            if (StringUtils.isNotBlank(sdkAuthDTO.getVersion())) {
                claim.put("version", sdkAuthDTO.getVersion());
            }
            //第五步，创建授权token信息
            return Response.ok(createAuth(claim, cloudAppInfoPO.getApiKey()));
        } catch (BusinessException e) {
            return Response.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.info("SDK鉴权接口异常:{}", sdkAuthDTO, e);
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 刷新鉴权token
     */
    @PostMapping("/token/refresh")
    public Response<AuthVo> sdkRefreshToken(@RequestBody RefreshTokenDTO tokenDTO) {
        try {
            JWTUtil.checkToken(tokenDTO.getToken());

            JWTClaimsSet claimSet = JWTUtil.getClaimSet(tokenDTO.getToken());
            Long appId = Convert.toLong(claimSet.getClaim("appId"));
            String userId = Convert.toStr(claimSet.getClaim("userId"));
            String tag = Convert.toStr(claimSet.getClaim("tag"));
            String scene = Convert.toStr(claimSet.getClaim("scene"));

            //第一步，校验刷新token是否与缓存一致
            String cachedRefreshToken = (String) redisTemplate.opsForValue().get(
                    String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_REFRESH_TOKEN, appId, userId));
            if (!StrUtil.equals(cachedRefreshToken, tokenDTO.getToken())) {
                return Response.fail(ResponseStatus.APPLICATION_AUTHORIZATION_EXPIRE);
            }
            //第二步，验证APP 是否存在
            CloudAppInfoPO cloudAppInfoPO = cloudAppInfoDubboService.loadAppInfoById(appId);
            if (cloudAppInfoPO == null) {
                return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
            }
            CloudUserPO userPO = existAndUpsertUser(tag, cloudAppInfoPO.getId());
            if (userPO == null) {
                return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
            }
            //第三步，获取设备信息
            DeviceVo deviceVo = deviceDubboService.getByDeviceTag(tag);
            if (deviceVo == null || !deviceVo.isActiveUse()) {
                return Response.fail(ResponseStatus.DEVICE_NOT_ACTIVATED);
            }
            //第四步，构建token信息
            Map<String, String> claim = new HashMap<>();
            claim.put("tag", tag);
            claim.put("regionId", Convert.toStr(deviceVo.getRegionId()));
            claim.put("userId", userId);
            claim.put("appId", String.valueOf(appId));
            claim.put("func", Convert.toStr(claimSet.getClaim("func")));
            claim.put("version", Convert.toStr(claimSet.getClaim("version")));
            if (StringUtils.isNotBlank(scene)) {
                claim.put("scene", scene);
            }
            //第四步，创建授权token信息
            return Response.ok(createAuth(claim, cloudAppInfoPO.getApiKey()));
        } catch (BusinessException e) {
            return Response.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.info("SDK鉴权刷新token接口异常:{}", tokenDTO, e);
            return Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private AuthVo createAuth(Map<String, String> claim, String apiKey) {
        String appId = claim.get("appId");
        String userId = claim.get("userId");
        String regionId = claim.get("regionId");
        WsUseSceneEnum scene = WsUseSceneEnum.find(claim.get("scene"));
        ApiVersionEnum apiVersionEnum = ApiVersionEnum.get(claim.get("version"));
        //第一步，获取app授权功能
        List<CloudAppFunctionVO> appFunctions = cloudAppFunctionDubboService.getCurrentAppFunctionByAppid(Long.parseLong(appId));
        //第二步，获取渠道配置
        JSONObject regionConfig = regionConfigDubboService.getConfig(Integer.parseInt(regionId));
        //第三步，生成请求token并缓存
        long accessTokenTime;
        RefreshTokenDTO refreshTokenDTO = null;
        long refreshTokenTime = 0L;
        // 版本v3增加刷新token机制
        if (apiVersionEnum == ApiVersionEnum.V3) {
            if (scene == WsUseSceneEnum.WEB) {
                accessTokenTime = JWTUtil.getTime(1, TimeUnit.DAYS); // WEB场景，1天有效
            } else {
                accessTokenTime = JWTUtil.getTime(5, TimeUnit.MINUTES); // 默认token 5分钟有效
            }
            refreshTokenTime = JWTUtil.getTime(TokenConstants.DEFAULT_REFRESH_TOKEN_EXPIRE, TokenConstants.DEFAULT_LOGIN_TIME_UNIT);
            String refreshToken = JWTUtil.createJWTToken(apiKey, claim, refreshTokenTime, TimeUnit.MILLISECONDS);
            redisTemplate.opsForValue().set(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_REFRESH_TOKEN, appId, userId), refreshToken,
                    refreshTokenTime, TimeUnit.MILLISECONDS);
            refreshTokenDTO = new RefreshTokenDTO().setToken(refreshToken).setExpiresIn(TimeUnit.MILLISECONDS.toSeconds(refreshTokenTime));
        } else {
            accessTokenTime = JWTUtil.getTime(TokenConstants.DEFAULT_LOGIN_EXPIRE, TokenConstants.DEFAULT_LOGIN_TIME_UNIT);
        }
        String accessToken = JWTUtil.createJWTToken(apiKey, claim, accessTokenTime, TimeUnit.MILLISECONDS);
        redisTemplate.opsForValue().set(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN, appId, userId),
                accessToken, accessTokenTime, TimeUnit.MILLISECONDS);
        //第四步，缓存token实体信息
        long tokenCacheExpire = Math.max(accessTokenTime, refreshTokenTime);
        AuthCache authCache = new AuthCache()
                .setVersion(apiVersionEnum)
                .setTag(claim.get("tag"))
                .setAppId(appId)
                .setRegionId(Convert.toInt(regionId))
                .setScene(scene);
        redisTemplate.opsForValue().set(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN_INFO, appId, userId),
                authCache, tokenCacheExpire, TimeUnit.MILLISECONDS);
        return AuthVo.initAuth(TokenVo.initToken(accessToken, TimeUnit.MILLISECONDS.toSeconds(accessTokenTime), refreshTokenDTO), appFunctions);
    }

    /**
     * 是否走注册流程
     *
     * @param tag
     * @return
     */
    private CloudUserPO existAndUpsertUser(String tag, Long appId) {
        if (StringUtils.isBlank(tag) || appId == null) {
            return null;
        }
        //判断这个tag 是否存在于用户中
        CloudUserPO userPO = cloudUserDubboService.loadUserByUsername(tag, appId);
        if (userPO != null) {
            return userPO;
        }
        return cloudUserDubboService.registerUserByTag(tag, appId);
    }

    public static void main(String[] args) {
        StringBuffer sb = new StringBuffer("10001");
        sb.append("1631005555624").append("10001").append("G3WTvnDyo71mjhIzveRSscJwKBDiXaOP");
        String str = 10001 + "1631007964039" + "10001" + "G3WTvnDyo71mjhIzveRSscJwKBDiXaOP";
        System.out.println(MD5.MD5Encode(str));
    }
}
