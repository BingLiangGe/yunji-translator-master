package com.yunjivip.cloud.ws.gateway.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Title: 百度配置参数实体
 * @Author: X-TAN
 * @Date: 2020/7/17 17:27
 */
@Data
@Component
@ConfigurationProperties(prefix = "baidu")
public class BaiDuProperty {
    @Value("https://openapi.baidu.com/oauth/2.0/token")
    private String authHost;
    @Value("http://vop.baidu.com/server_api")
    private String asrHost;
    @Value("http://tsn.baidu.com/text2audio")
    private String ttsHost;
    @Value("https://fanyi-api.baidu.com")
    private String ttHost;

    @Value("20210908000938271")
    private String ttApiKey;
    @Value("hxWnYCU7UoUm2e4pvDwY")
    private String ttSecretKey;

//    @Value("YVNt8PY0r5nxVPCGMTc90uB8")
//    private  String ttsApiKey;
//    @Value("uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy")
//    private String ttsSecretKey;
    //云集智能
//    @Value("I5CpK9Ul5zupEzo3tsaHs46i")
//    private  String ttsApiKey;
//    @Value("PIDa66qAuqzsL5WgMQ7Lx67iDop2N2i4")
//    private String ttsSecretKey;

    //新开智能
    @Value("7pVKk0fM1lTTwoTJW0bbp4wY")
    private  String ttsApiKey;
    @Value("8URrV0KeSJcxyvzyyvokwWx9CBES2uhu")
    private String ttsSecretKey;

//    @Value("OCeKl6R5y5NOWQhvqi7jGMNF")
//    private String apiKey;
//    @Value("sGP00zeiWyKt0nDqco8rSu6wHxsSPC3s")
//    private String secretKey;
}
