package com.yunjivip.cloud.admin.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;

/**
 * 翻译服务源初始缓存数据
 *
 * @author: X-TAN
 * @date: 2021-05-11 18:23
 */
@Slf4j
@Configuration
public class CacheInit implements ApplicationListener<ApplicationStartedEvent> {

    @Autowired
    private TransChannelCacheInit transChannelCacheInit;

    @Autowired
    private TransChannelWeightCacheInit transChannelWeightCacheInit;

    @Autowired
    private TransChannelLangSupportCacheInit transChannelLangSupportCacheInit;

    @Autowired
    private TransRegionConfigCacheInit transRegionConfigCacheInit;

    @Autowired
    private TransYunJiOcrCacheInit transYunJiOcrCacheInit;

    /**
     * @Author face
     * @Description 初始化DB信息到缓存
     * @Date 2021/11/10
     **/
    private void projectCacheDbInit(boolean flag) {
        //加载通道信息
        transChannelCacheInit.init(flag);
        //初始化语言
        transChannelLangSupportCacheInit.init(flag);
        //加载渠道权重
        transChannelWeightCacheInit.init(flag);
        //翻译设备渠道配置
        transRegionConfigCacheInit.init(flag);
        //OCR 信息缓存
        transYunJiOcrCacheInit.init();
    }

    /**
     * @Author face
     * @Description 初始化DB信息到缓存重新载入
     * @Date 2021/11/10
     **/
    public void projectCacheDbReloadInit() {
         this.projectCacheDbInit(Boolean.TRUE);
    }

    /**
     * @Author face
     * @Description 项目启动完成添加缓存
     * @Date 2021/11/10
     **/
    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
        projectCacheDbInit(Boolean.TRUE);
    }
}
