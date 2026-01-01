package com.yunjivip.cloud.api.controller;

import cn.hutool.core.util.StrUtil;
import com.yunjivip.cloud.api.dto.DeviceShareBindInfoApiDTO;
import com.yunjivip.cloud.api.dto.DeviceShareCodeDTO;
import com.yunjivip.cloud.api.message.DeviceShareMqProducer;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.DeviceShareBindInfoDTO;
import com.yunjivip.cloud.dubbo.service.device.DeviceShareDubboService;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 设备共享 Controller
 * <p>
 * Created by mike on 2025/05/16
 */
@RestController
@RequestMapping("/device/share")
public class DeviceShareController {

    @Autowired
    private DeviceShareMqProducer deviceShareMqProducer;
    @DubboReference
    private DeviceShareDubboService deviceShareDubboService;

    /**
     * 获取或生成配对码
     */
    @GetMapping("/code")
    public Response<DeviceShareCodeDTO> code(@ApiAuth ApiAuthEntity auth) {
        String code = deviceShareDubboService.getOrCreateCode(Long.valueOf(auth.getAppId()), auth.getTag());
        return Response.ok(new DeviceShareCodeDTO(code));
    }

    /**
     * 绑定设备
     */
    @PostMapping("/bind")
    public Response<DeviceShareBindInfoApiDTO> bind(@ApiAuth ApiAuthEntity auth, @RequestBody DeviceShareCodeDTO codeDTO) {
        if (codeDTO == null || StrUtil.isBlank(codeDTO.getCode())) {
            return Response.fail(ResponseStatus.ILLEGAL_REQUEST);
        }
        deviceShareDubboService.bind(auth.getTag(), codeDTO.getCode());
        // 发送绑定消息
        DeviceShareBindInfoDTO bindInfo = deviceShareDubboService.bindInfo(auth.getTag());
        deviceShareMqProducer.sendBindOrUnbind(bindInfo, true);
        return Response.ok(new DeviceShareBindInfoApiDTO(bindInfo));
    }

    /**
     * 解绑设备
     */
    @GetMapping("/unbind")
    public Response<?> unbind(@ApiAuth ApiAuthEntity auth) {
        DeviceShareBindInfoDTO bindInfo = deviceShareDubboService.bindInfo(auth.getTag());
        // 解绑
        deviceShareDubboService.unbind(auth.getTag());
        // 发送解绑消息
        deviceShareMqProducer.sendBindOrUnbind(bindInfo, false);
        return Response.ok();
    }

    /**
     * 查询绑定信息
     */
    @GetMapping("/bindInfo")
    public Response<DeviceShareBindInfoApiDTO> bindInfo(@ApiAuth ApiAuthEntity auth) {
        return Response.ok(new DeviceShareBindInfoApiDTO(deviceShareDubboService.bindInfo(auth.getTag())));
    }
}
