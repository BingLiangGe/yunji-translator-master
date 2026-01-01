package com.yunjivip.cloud.gateway.filter;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.NettyWriteResponseFilter;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * @author snh
 * @description: TODO
 * @date 2022/3/3
 */
@Component
@Slf4j
public class JsonResponseWrapperFilter implements ComplexFilter {

    private static Map<String,String> languageMap=new HashMap<>();

    @Autowired
    private MessageSource messageSource;

    private static final String LANGUAGE_TGA="lang";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //针对某些路由跳过全局过滤
//        if(exchange.getAttributes().get("")!=null){
//            return chain.filter(exchange);
//        }
        ServerHttpResponseDecorator build = ServerHttpResponseDecoratorHelper.build(exchange, (originalBody) -> {
            String requestUri = exchange.getRequest().getPath().pathWithinApplication().value();
            MediaType contentType = exchange.getResponse().getHeaders().getContentType();
            log.info("Request [{}] response content-type is {}", requestUri, contentType);
            if (MediaType.APPLICATION_JSON.isCompatibleWith(contentType))
                return rewriteBody(exchange, originalBody);
            else
                return Mono.just(originalBody);

        });
        ServerWebExchange newExchange=exchange.mutate().response(build).build();
        return chain.filter(newExchange);
    }

    @Override
    public int getOrder() {
        return NettyWriteResponseFilter.WRITE_RESPONSE_FILTER_ORDER-1;
    }

    private Mono<byte[]> rewriteBody(ServerWebExchange exchange,byte[] originalBody){
        HttpStatus originalResponseStatus = exchange.getResponse().getStatusCode();
        log.debug("Response status code is {}, body is {}",originalResponseStatus, new String(originalBody));
        try {
            String lang = exchange.getRequest().getHeaders().getFirst(LANGUAGE_TGA);
            Locale locale=Locale.getDefault();
            if(StringUtils.isNotBlank(lang)){
                locale = new Locale(lang,languageMap.get(lang));
//                String[] split = lang.split("_");
//                locale = new Locale(split[0], split[1]);
            }
//            log.info("当前访问语言：{}",locale);
            JSON json = (JSON) JSON.parse(originalBody);
            if (json instanceof JSONObject) {
                JSONObject response  = (JSONObject) json;
                Integer code = response.getInteger("code");
                if (code != null) {
                    String message = messageSource.getMessage(ResponseStatus.ofValue(code).getI18nKey(), null, locale);
                    response.put("msg", message);
                }
            }
            return Mono.just(JSON.toJSONBytes(json, SerializerFeature.WriteMapNullValue));
        } catch (Exception e) {
            log.error("解析下游响应体异常，返回原数据");
            return Mono.just(originalBody);
        }
    }


    static {
        languageMap.put("zh","CN");
        languageMap.put("ja","JP");
        languageMap.put("en","US");
        languageMap.put("ko","KR");
    }
}
