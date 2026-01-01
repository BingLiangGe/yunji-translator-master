package com.yunjivip.cloud.admin.controller;

import com.yunjivip.cloud.admin.cache.CacheInit;
import com.yunjivip.cloud.starter.provider.newtranx.base.RestResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Author face
 * @Description 监控入口
 * @Date 2021/11/10
 **/
@RestController
@RequestMapping("/open/api/monitor")
public class MonitorController {

    @Autowired
    private CacheInit cacheInit;

    /**
     * @Author face
     * @Description 初始化缓存重新载入
     * @Date 2021/11/10
     **/
    @GetMapping("reloadCacheDbInit")
    public RestResult projectCacheDbReloadInit() {
        cacheInit.projectCacheDbReloadInit();
        return RestResult.SUCCESS("初始化缓存重新载入成功");
    }
}
