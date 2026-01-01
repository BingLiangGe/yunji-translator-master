package com.yunjivip.cloud.ws.gateway.controller;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.time.Duration;

/**
 * SseController SSE控制器
 * <p>
 * Created by mike on 2025/03/03
 */
@RestController
@RequestMapping("/sse")
public class SseController {

    @GetMapping(value = "/reactive-sse", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamReactive() {
        return Flux.interval(Duration.ofSeconds(1))
                .map(sequence -> "Reactive Event " + sequence);
    }
}
