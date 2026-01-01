package com.yunjivip.cloud.auth.controller;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.auth.dto.AdminLoginDTO;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.BearerTokenUtil;
import com.yunjivip.cloud.dubbo.service.admin.AdminDubboService;
import com.yunjivip.cloud.dubbo.vo.admin.AdminTokenVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.http.HttpHeaders;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台 auth
 * <p>
 * Created by mike on 2024/11/10
 */
@Slf4j
@RestController
@RequestMapping("/admin")
public class AdminAuthController  {

    @DubboReference
    private AdminDubboService adminDubboService;

    /**
     * 管理后台登录
     */
    @PostMapping("/token")
    public Response<AdminTokenVo> token(@Validated @RequestBody AdminLoginDTO loginDTO) {
        AdminTokenVo tokenVo = adminDubboService.createToken(loginDTO.getAppId(),
                StrUtil.trimToNull(loginDTO.getUsername()), StrUtil.trimToNull(loginDTO.getPassword()));
        return Response.ok(tokenVo);
    }

    /**
     * 获取token信息
     */
    @GetMapping("/tokenInfo")
    public Response<AdminTokenVo> tokenInfo(@RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken) {
        String token = BearerTokenUtil.getToken(bearerToken);
        if (StrUtil.isBlankOrUndefined(token)) {
            return Response.fail(ResponseStatus.BAD_REQUEST);
        }
        return Response.ok(adminDubboService.tokenInfo(token));
    }

    /**
     * 登出
     */
    @GetMapping("/logout")
    public Response<AdminTokenVo> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String bearerToken) {
        String token = BearerTokenUtil.getToken(bearerToken);
        if (StrUtil.isBlankOrUndefined(token)) {
            return Response.fail(ResponseStatus.BAD_REQUEST);
        }
        adminDubboService.logout(token);
        return Response.ok();
    }
}
