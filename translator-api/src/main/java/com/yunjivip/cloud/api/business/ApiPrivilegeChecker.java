package com.yunjivip.cloud.api.business;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.dubbo.service.DeviceDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * ApiPrivilegeChecker api权限检查器
 * <p>
 * Created by mike on 2025/02/24
 */
@Slf4j
@Component
public class ApiPrivilegeChecker {

    // mosstalk业务服务检查设备功能权限url
    @Value("${mosstalk.devicePrivilegeUsageUrl}")
    private String privilegeCheckUrl;
    // mosstalk api响应成功码
    @Value("${mosstalk.successCode:200}")
    private Integer successCode;

    @DubboReference
    private DeviceDubboService deviceDubboService;

    public void checkApiAndThrow(String tag, String businessType) {
        if (checkApi(tag, businessType)) {
            throw new BusinessException(ResponseStatus.PRIVILEGES_UNAVAILABLE);
        }
    }

    public boolean checkApi(String tag, String businessType) {
        Integer regionId = deviceDubboService.getRegionId(tag);
        JSONObject businessTypeUsages;
        if (regionId != null && MapUtil.isNotEmpty((businessTypeUsages = getBusinessTypeUsages(regionId, tag)))) {
            Boolean isUsable = businessTypeUsages.getBoolean(businessType);
            return isUsable != Boolean.FALSE;
        }
        return true;
    }

    private JSONObject getBusinessTypeUsages(Integer regionId, String tag) {
        HttpRequest request = HttpUtil.createGet(privilegeCheckUrl)
                .form("regionId", regionId)
                .form("deviceTag", tag)
                .timeout(5000);
        try (HttpResponse response = request.execute()) {
            String body = response.body();
            JSONObject json;
            if (!response.isOk() || StrUtil.isBlank(body)
                    || !Objects.equals((json = JSON.parseObject(body)).getInteger("code"), successCode)) {
                log.error("===> 检测API功能权限异常。regionId: {}, tag: {}, data: {}", regionId, tag, body);
                throw new BusinessException(ResponseStatus.SERVICE_UNAVAILABLE);
            }
            return json.getJSONObject("data");
        }
    }
}
