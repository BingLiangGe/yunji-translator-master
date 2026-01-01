package com.yunjivip.cloud.admin.dubbo.trans;

import com.yunjivip.cloud.admin.cache.TransChannelWeightCacheInit;
import com.yunjivip.cloud.dubbo.service.trans.TransCacheRefreshDubboService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/19
 */
@DubboService
public class TransCacheRefreshDubboServiceImpl implements TransCacheRefreshDubboService {

    @Autowired
    private TransChannelWeightCacheInit channelWeightCacheInit;

    @Override
    public boolean refreshLangWeightCache(boolean flag) {
        channelWeightCacheInit.init(flag);
        return true;
    }
}
