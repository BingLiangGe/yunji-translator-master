package com.yunjivip.cloud.ws.gateway.config;

import cn.hutool.core.collection.CollUtil;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EventSubscribeProperty 事件订阅属性
 * <p>
 * Created by mike on 2025/04/20
 */
@Data
@Component
@RefreshScope
@ConfigurationProperties("subscribe")
public class EventSubscribeProperty {

    /**
     * 订阅集合Map
     */
    private Map<WsApiCodeEnum, Business> businessMap = new HashMap<>();

    @Data
    public static class Business {
        /**
         * 订阅业务类型
         */
        private List<String> types;
    }

    /**
     * 是否包含订阅的业务
     *
     * @param codeEnum     WsApiCode
     * @param businessType 业务类型
     */
    public boolean containsBusinessType(WsApiCodeEnum codeEnum, String businessType) {
        Business business = businessMap.get(codeEnum);
        return business != null && CollUtil.contains(business.getTypes(), businessType);
    }
}
