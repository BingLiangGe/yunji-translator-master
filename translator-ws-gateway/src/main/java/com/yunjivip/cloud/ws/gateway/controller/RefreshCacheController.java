package com.yunjivip.cloud.ws.gateway.controller;

import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.service.trans.TransCacheRefreshDubboService;
import com.yunjivip.cloud.ws.gateway.lang.cache.TransChannelCache;
import com.yunjivip.cloud.ws.gateway.lang.cache.TransChannelLangSupportCache;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequestMapping("/cache")
@RestController
public class RefreshCacheController {

    @Autowired
    private TransChannelCache channelCache;
    @Autowired
    private TransChannelLangSupportCache langSupportCache;
    @DubboReference
    private TransCacheRefreshDubboService cacheRefreshDubboService;

    @GetMapping("/refresh")
    public Response<Void> refreshCache(){
        channelCache.refreshCache();
        langSupportCache.refreshCache();
        cacheRefreshDubboService.refreshLangWeightCache(true);
        return Response.okMessage("缓存刷新成功");
    }

}
