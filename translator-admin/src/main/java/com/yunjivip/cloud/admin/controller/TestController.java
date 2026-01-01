package com.yunjivip.cloud.admin.controller;

import com.alibaba.fastjson.JSONArray;
import com.yunjivip.cloud.admin.model.dto.TagDTO;
import com.yunjivip.cloud.admin.model.vo.DeviceInStorageVO;
import com.yunjivip.cloud.admin.service.TestService;
import com.yunjivip.cloud.core.model.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

/**
 * test
 *
 * @author: X-TAN
 * @date: 2021-05-18 14:04
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private TestService testService;

    /**
     * 百度语言支持测试
     *
     * @return
     */
    @PostMapping("/language/baidu")
    public Mono<Response<JSONArray>> baiduLanguageTest(@RequestParam("text") Mono<String> mono) {
        return mono.map(it -> {
            return Response.ok(testService.baiduLanguageTest(it));
        });
    }

    /**
     * 小牛语言支持测试
     *
     * @param mono
     * @return
     */
    @PostMapping("/language/niu")
    public Mono<Response<JSONArray>> niuLanguageTest(@RequestParam("text") Mono<String> mono) {
        return mono.map(it -> {
            return Response.ok(testService.niuLanguageTest(it));
        });
    }

    /**
     * google 语言支持测试
     *
     * @param mono
     * @return
     */
    @PostMapping("/language/google")
    public Mono<Response<JSONArray>> googleLanguageTest(@RequestParam("text") Mono<String> mono) {
        return mono.map(it -> {
            return Response.ok(testService.googleLanguageTest(it));
        });
    }

    /**
     * 微软语言支持测试
     *
     * @param mono
     * @return
     */
    @PostMapping("/language/microsoft")
    public Mono<Response<JSONArray>> microsoftLanguageTest(@RequestParam("text") Mono<String> mono) {
        return mono.map(it -> {
            return Response.ok(testService.microsoftLanguageTest(it));
        });
    }

    /**
     * 新译语言支持测试
     *
     * @param mono
     * @return
     */
    @PostMapping("/language/newtranx")
    public Mono<Response<JSONArray>> newTranxLanguageTest(@RequestParam("text") Mono<String> mono) {
        return mono.map(it -> {
            return Response.ok(testService.newTranxLanguageTest(it));
        });
    }

    /**
     * 设备入库或更换渠道接口
     * 接收一个设备信息（DeviceInStorageVO）对象：
     * - 如果设备（deviceTag）不存在于数据库中，则进行设备入库操作；
     * - 如果设备已存在，则更新其所属的渠道信息（regionId）；
     */
    @PostMapping("/upsert-channel")
    public Mono<Response<JSONArray>> upsertDeviceChannel(@RequestBody Mono<DeviceInStorageVO> mono) {
        // 处理请求体中的设备信息
        return mono.map(vo -> {
            // 调用服务层进行设备入库或渠道更新的业务处理，并封装为统一响应对象
            return Response.ok(testService.upsertDeviceChannel(vo));
        });
    }

    /**
     * 获取应用简要信息
     */
    @GetMapping("/get-cloud-app-info")
    public Mono<Response<JSONArray>> getCloudAppInfo() {
        // 查询并封装为响应
        return Mono.just(Response.ok(testService.getCloudAppInfo()));

    }

    /**
     * 重置离线授权证书
     */
    @DeleteMapping("/resetOfflineCert")
    public Mono<Response<?>> resetOfflineCert(Mono<TagDTO> mono) {
        return mono.map(tag -> {
            testService.resetOfflineCert(tag.getTag());
            return Response.ok();
        });
    }
}

