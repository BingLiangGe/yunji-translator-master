package com.yunjivip.cloud.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.BearerTokenUtil;
import com.yunjivip.cloud.dubbo.service.admin.AdminDubboService;
import com.yunjivip.cloud.dubbo.vo.admin.AdminTokenVo;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * 管理后台身份认证过滤器
 * <p>
 * Created by mike on 2024/11/10
 *
 * @see AbstractGatewayFilterFactory
 */
@Slf4j
@Component
public class AdminAuthInfoGatewayFilter extends AbstractGatewayFilterFactory<Object> {

    @DubboReference
    private AdminDubboService adminDubboService;

    @Override
    public GatewayFilter apply(Object config) {
        return (exchange, chain) -> {
            ServerHttpRequest request = exchange.getRequest();
            ServerHttpResponse response = exchange.getResponse();
            String bearerToken = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
            String token = BearerTokenUtil.getToken(bearerToken);
            if (StrUtil.isBlankOrUndefined(token)) {
                return fail(response, Response.fail(ResponseStatus.BAD_REQUEST));
            }
            AdminTokenVo adminTokenVo;
            try {
                adminTokenVo = adminDubboService.tokenInfo(token);
            } catch (BusinessException e) {
                return fail(response, Response.fail(e.getCode(), e.getMsg()));
            } catch (Exception e) {
                return fail(response, Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR));
            }
            ServerHttpRequest mutateRequest = request.mutate()
                    .header("ADMIN-TOKEN", token)
                    .header("ADMIN-APP-ID", String.valueOf(adminTokenVo.getAppId()))
                    .header("ADMIN-USERNAME", adminTokenVo.getUsername())
                    .build();
            ServerWebExchange mutateExchange = exchange.mutate().request(mutateRequest).build();
            exchange.getAttributes().put("StartTime", System.currentTimeMillis());
            return chain.filter(mutateExchange).then(Mono.fromRunnable(() -> {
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

    private Mono<Void> fail(ServerHttpResponse response, Response<?> respData) {
        response.setStatusCode(HttpStatus.OK);
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer wrap = response.bufferFactory()
                .wrap(JSON.toJSONString(respData)
                .getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(wrap));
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
}
