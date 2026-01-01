package com.yunjivip.cloud.api.common.model;

import lombok.Data;

/**
 * WeatherRequest 天气请求
 * <p>
 * Created by mike on 2025/04/20
 */
@Data
public class WeatherRequest {
    /**
     * 位置，支持：城市 ID、城市中文名、省市名称组合、城市拼音/英文名、城市拼音/英文名、经纬度、IP 地址
     */
    private String location;
    /**
     * 语言，默认：zh-Hans
     **/
    private String language;
    /**
     * 单位：c、f；默认：c
     **/
    private String unit;
}
