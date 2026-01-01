package com.yunjivip.cloud.ws.gateway.event.subscriber;

import com.google.common.cache.*;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.event.EventBean;
import com.yunjivip.cloud.core.event.EventSubscriber;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.UsageCollectionRabbitMq;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.event.model.SessionEvent;
import com.yunjivip.cloud.ws.gateway.event.model.VtResponseEvent;
import com.yunjivip.cloud.ws.gateway.event.model.VtStartOrEndEvent;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * VTConsumeTimeSubscriber VT消费时间推送处理
 * <p>
 * Created by mike on 2025/03/02
 */
@Slf4j
@Component
public class VtConsumeTimeSubscriber implements RemovalListener<VTRequest, ScheduledFuture<?>> {

    @Autowired
    private VTCache vtCache;
    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private UsageCollectionRabbitMq usageCollectionRabbitMq;
    private final ScheduledExecutorService executor = Executors.
            newScheduledThreadPool(Runtime.getRuntime().availableProcessors() * 2);
    private final Cache<VTRequest, ScheduledFuture<?>> timeFutureCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .removalListener(RemovalListeners.asynchronous(this, Executors.newCachedThreadPool()))
            .build();

    @PreDestroy
    public void destroy() {
        executor.shutdown();
        timeFutureCache.invalidateAll();
    }

    @Override
    public void onRemoval(RemovalNotification<VTRequest, ScheduledFuture<?>> notification) {
        VTRequest request = notification.getKey();
        ScheduledFuture<?> future = notification.getValue();
        if (request != null && future != null) {
            Session session = vtCache.getSession(request.getSeq());
            log.info("--> 取消VT消费推送定时器, cause: {}, tag: {}, seq: {}, sid: {}", notification.getCause(),
                    Optional.ofNullable(session).map(Session::getTag).orElse(null),
                    request.getSeq(), request.getSid());
            if (session != null) {
                sendUsage(session, request); // 看看还有没有存在的耗时未推送，有就继续推送
                future.cancel(true); // 已移除，取消任务
            }
        }
    }

    @EventBean(VtStartOrEndEvent.class)
    EventSubscriber<VtStartOrEndEvent> vtStartOrEnd() {
        return event -> {
            VTRequest request = event.getRequest();
            if (request == null || event.getSession() == null) {
                log.warn("--> vtStartOrEnd event, request: {}, session: {}", request, event.getSession());
                return;
            }
            FlagEnum flag = event.getFlag();
            if (flag == FlagEnum.START) {
                // 提交延迟任务，1分钟执行一次
                timeFutureCache.put(request, executor.scheduleWithFixedDelay(
                        () -> sendUsage(event.getSession(), request),
                        1L, 1L, TimeUnit.MINUTES));
            }
            if (flag == FlagEnum.END || flag == FlagEnum.VEND) {
                log.info("--> VT结束, tag: {}, seq: {}, flag: {}", event.getSession().getTag(), request.getSeq(), flag);
                timeFutureCache.invalidate(request); // VT结束, 销毁缓存
            }
        };
    }

    @EventBean(VtResponseEvent.class)
    EventSubscriber<VtResponseEvent> vtResponse() {
        return event -> {
            VTRequest request = event.getRequest();
            if (request == null || event.getSession() == null) {
                log.warn("--> vtResponse event, request: {}, session: {}", request, event.getSession());
                return;
            }
            synchronized (request) {
                long currentTimeMillis = System.currentTimeMillis();
                Long costTime = request.getCostTime();
                if (request.getLastTime() == null) {
                    costTime = currentTimeMillis - request.getStartTime();
                } else {
                    costTime += currentTimeMillis - request.getLastTime();
                }
                log.debug("--> VT耗时累计, tag: {}, seq: {}, value: {} -> {}",
                        event.getSession().getTag(), request.getSeq(), request.getCostTime(), costTime);
                request.setCostTime(costTime);
                request.setLastTime(currentTimeMillis);
            }
        };
    }

    @EventBean(SessionEvent.class)
    EventSubscriber<SessionEvent> vtSessionClose() {
        return event -> {
            if (event.isOnClose()) {
                String sid = event.getSession().id().asLongText();
                BaseRequest request = sessionCache.getRequest(sid);
                if (request instanceof VTRequest) {
                    log.info("--> VT session关闭, tag: {}, seq: {}", event.getSession().getTag(), request.getSeq());
                    timeFutureCache.invalidate((VTRequest) request); // session关闭，销毁缓存
                }
            }
        };
    }

    private void sendUsage(Session session, VTRequest request) {
        if (session != null && request != null
                && request.getCostTime() != null && request.getCostTime() > 0L
                && StringUtils.isNotBlank(request.getBusinessId())
                && StringUtils.isNotBlank(request.getVtBusinessType())) {
            // 发送 vt 耗时给业务进行计费处理
            long second = TimeUnit.MILLISECONDS.toSeconds(request.getCostTime());
            log.info("--> 推送VT消费时长秒数, tag: {}, seq: {}, value：{}", session.getTag(), request.getSeq(), second);
            usageCollectionRabbitMq.vtUsageDurationPush(request.getVtBusinessType(), session,
                    request.getBusinessId(), request.getFrom(), request.getTo(), request.getTranslator().name(), second);
            request.setCostTime(0L); // 重置耗时
        }
    }
}
