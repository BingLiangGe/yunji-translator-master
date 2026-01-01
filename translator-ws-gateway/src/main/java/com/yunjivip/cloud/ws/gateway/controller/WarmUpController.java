package com.yunjivip.cloud.ws.gateway.controller;

import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.ws.gateway.model.http.WarnUpDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author snh
 * @description: 模型预热
 * @date 2022/9/15
 */
@Slf4j
@RequestMapping("/warm/up")
@RestController
public class WarmUpController {

    /**
     * @Description 模型预热
     **/
    @PostMapping("/mode")
    public Response<Object> languageWarmup(@RequestBody WarnUpDTO dto) {
        log.info("开始预热模型, action：{}, from：{}, to：{}", dto.getAction(), dto.getFrom(), dto.getTo());
        return Response.ok();
    }
}
