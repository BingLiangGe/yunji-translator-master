package com.yunjivip.cloud.admin.property;

import com.yunjivip.cloud.core.constants.AdminConstants;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员配置属性
 * <p>
 * Created by mike on 2024/11/10
 */
@Data
@RefreshScope
@ConfigurationProperties("admin")
public class AdminProperties {

    public static final Long APP_ID = AdminConstants.MOSSTALK_APPID; // mosstalk appId

    /**
     * token生成秘钥key
     */
    private String appKey = "xoak4NEIaMrpDlxK";

    /**
     * token过期时间天数
     */
    private Long tokenExpireDays = 7L;
    /**
     * 账号列表
     */
    private Map<String, String> account = new HashMap<>();
}
