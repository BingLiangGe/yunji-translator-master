package com.yunjivip.cloud.gateway.controller;

import com.yunjivip.cloud.gateway.token.TokenTools;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * TestController 测试控制器
 * <p>
 * Created by mike on 2025/03/22
 */
@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/token/encode")
    public String tokenEncode(@RequestParam String token) {
        byte[] bytes = TokenTools.encoder(token);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    @GetMapping("/token/decode")
    public String tokenDecode(@RequestParam String token, @RequestParam(defaultValue = "1") int version) {
        byte[] bytes = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), version);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
