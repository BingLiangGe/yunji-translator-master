package com.yunjivip.cloud.api.common;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.yunji.logger.RequestUtils;
import com.yunjivip.cloud.api.common.model.WeatherRequest;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Optional;

/**
 * WeatherController 天气Controller
 * <p>
 * Created by mike on 2025/04/20
 */
@Slf4j
@RestController
@RequestMapping("/weather")
public class WeatherController {

    private static final String[] apiKeys = {"SufvkCnFmavBBMhA2", "SpdsP570HJ3ZyF7Ce"};

    /**
     * 实时天气
     */
    @GetMapping("/now")
    public Mono<Response<JSON>> nowWeather(Mono<WeatherRequest> request) {
        return request.map(it -> {
            String location = Optional.ofNullable(it.getLocation()).orElseGet(RequestUtils::getRequestRealIp);
            JSON data = getNowWeather(location, it.getLanguage(), it.getUnit());
            if (data != null) {
                return Response.ok(data);
            }
            return Response.fail(ResponseStatus.SERVICE_UNAVAILABLE);
        });
    }

    /**
     * 获取实时天气
     * <p>
     * 天气来源：心知天气
     * 免费版：永久不限访问量、频率 1次/秒
     * <p>
     * <a href="https://seniverse.yuque.com/hyper_data/api_v3/nyiu3t">心知天气API文档</a>
     * <p>
     * <a href="https://seniverse.yuque.com/hyper_data/api_v3/lh44e9">language支持列表</a>
     * <p>
     * <a href="https://seniverse.yuque.com/hyper_data/api_v3/yev2c3">天气现象代码说明</a>
     */
    private JSON getNowWeather(String location, String language, String unit) {
        try (HttpResponse response = HttpUtil.createGet("https://api.seniverse.com/v3/weather/now.json")
                .form("key", RandomUtil.randomEle(apiKeys))
                .form("location", location)
                .form("language", StrUtil.blankToDefault(language, "zh-Hans"))
                .form("unit", StrUtil.blankToDefault(unit, "c"))
                .timeout(3000)
                .execute()) {
            if (response.isOk()) {
                return (JSON) JSON.parse(response.body());
            }
            log.error("心知天气 返回错误, httpCode: {}, response: {}", response.getStatus(), response.body());
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
