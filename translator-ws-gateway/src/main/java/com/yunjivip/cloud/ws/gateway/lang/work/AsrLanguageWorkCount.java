package com.yunjivip.cloud.ws.gateway.lang.work;

import lombok.Data;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/30
 */
@Data
public class AsrLanguageWorkCount {

    /**
     * 语言ID
     */
    private Integer langId;

    /**
     * 最后一次记录的时间
     */
    private Long lastTime;

    //记录次数：连续超过指定次数将限制该语言跟通道无法使用，需等30分钟之后回收当前已被限制的通道
    private AtomicInteger count;
}
