package com.yunjivip.cloud.api.controller;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.api.dto.WebSocketAuthDTO;
import com.yunjivip.cloud.api.property.TokenProperty;
import com.yunjivip.cloud.api.vo.WsAuthVO;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.AesUtil;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.core.utils.MD5Utils;
import com.yunjivip.cloud.dubbo.service.admin.VspAppInfoDubboService;
import com.yunjivip.cloud.dubbo.service.admin.VspInfoDubboService;
import com.yunjivip.cloud.dubbo.vo.vsp.VspAppInfoVO;
import com.yunjivip.cloud.dubbo.vo.vsp.VspInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 授权接口
 *
 * @author: X-TAN
 * @date: 2021-05-15 09:43
 */
@Slf4j
@RestController
public class WebSocketAuthController {

    @Autowired
    private TokenProperty tokenProperty;

    @DubboReference
    private VspInfoDubboService vspInfoDubboService;

    @DubboReference
    private VspAppInfoDubboService vspAppInfoDubboService;

    /**
     * 获取授权访问WS的token
     *
     * @param mono
     * @return
     */
    @PostMapping("/ws/token")
    public Mono<Response<WsAuthVO>> wsAuth(@RequestBody @Validated Mono<WebSocketAuthDTO> mono) {
        return mono.map(it -> {
            //根据appBizId查询APP信息
            VspAppInfoVO info = vspAppInfoDubboService.getAppInfoByBizId(it.getAppBizId());
            if (null == info) {
                return Response.fail(ResponseStatus.NOT_FOUND, "app不存在，错误的请求");
            }

            //通过查询到的aes秘钥解密字符串
            String jsonData = AesUtil.decryptCbcMode(it.getDataStr(), info.getAppKey(), info.getIvSecretKey());
            if (StringUtils.isBlank(jsonData)) {
                return Response.fail(ResponseStatus.BAD_REQUEST, "dataStr无法解析");
            }

            // 解析成功，将json转换为实体
            WebSocketAuthDTO.DataStrDTO dataStrDTO = JSON.parseObject(jsonData, WebSocketAuthDTO.DataStrDTO.class);
            if (null == dataStrDTO) {
                return Response.fail(ResponseStatus.BAD_REQUEST, "无法序列化该dataStr");
            }

            //使用系统中的MD5校验规则，与传输的签名进行比对
            VspInfoVO vspInfo = vspInfoDubboService.getInfoByVspId(info.getVspId());
            String md5SourcesStr = String.format("%s-%d", vspInfo.getVspBizId(), dataStrDTO.getTime());
            if (!MD5Utils.MD5Encode(md5SourcesStr).equals(dataStrDTO.getSign())) {
                return Response.fail(ResponseStatus.BAD_REQUEST, "签名有误");
            }

            Map<String, String> claims = new HashMap<>();
            claims.put("appBizId", info.getAppBizId());
            claims.put("tag", dataStrDTO.getTag());
            //开始生成JWT_Token
            String jwtToken = JWTUtil.createJWTToken(info.getAppKey(), claims, tokenProperty.getExpire(), TimeUnit.DAYS);
            return Response.ok(WsAuthVO.init(jwtToken, JWTUtil.getTime(tokenProperty.getExpire(), TimeUnit.DAYS)));
        });
    }
}


