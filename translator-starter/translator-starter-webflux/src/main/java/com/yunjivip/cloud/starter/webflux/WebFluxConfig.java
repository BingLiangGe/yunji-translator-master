package com.yunjivip.cloud.starter.webflux;

import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.reactive.result.method.annotation.ArgumentResolverConfigurer;

/**
 * web配置
 *
 * @author: X-TAN
 * @date: 2021-05-05 19:14
 */
public class WebFluxConfig implements WebFluxConfigurer {

    @Override
    public void configureArgumentResolvers(ArgumentResolverConfigurer configurer) {
        configurer.addCustomResolver(new AuthInfoHandlerMethodArgumentResolver());
        WebFluxConfigurer.super.configureArgumentResolvers(configurer);
    }
}
