package com.yunjivip.cloud.starter.provider.ai;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * AiServerFactory 人工智能服务器工厂
 * <p>
 * Created by mike on 2025/04/17
 */
@Component
public class AiServerFactory {
    private final Map<String, AiServer> aiServers = new HashMap<>();
    @Autowired
    private AiConfig aiConfig;

    public AiServerFactory(ListableBeanFactory beanFactory) {
        beanFactory.getBeansOfType(AiServer.class).forEach((beanName, aiServer) -> {
            String provider = StrUtil.removeSuffix(beanName, "AiServer");
            aiServers.put(provider, aiServer);
        });
    }

    public AiServer getAiServer() {
        String provider = aiConfig.getProvider();
        AiServer aiServer = aiServers.get(provider);
        if (aiServer != null) {
            return aiServer;
        }
        throw new BusinessException(ResponseStatus.SERVICE_UNAVAILABLE);
    }
}
