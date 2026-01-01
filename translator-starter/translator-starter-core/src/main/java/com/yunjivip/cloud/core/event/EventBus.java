package com.yunjivip.cloud.core.event;

import cn.hutool.core.util.TypeUtil;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.AnnotatedBeanDefinition;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.type.MethodMetadata;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Hooks;
import reactor.core.publisher.Sinks;
import reactor.core.scheduler.Schedulers;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * EventBus 事件总线
 * <p>
 * Created by mike on 2025/04/15
 *
 * @see ApplicationContextAware
 */
@Slf4j
@SuppressWarnings({"unchecked", "rawtypes"})
public class EventBus implements ApplicationContextAware {
    // 创建事件Sink，背压缓冲。设置背压容量大小为5000
    private static final Sinks.Many<Event> eventSink = Sinks.many().multicast().onBackpressureBuffer(5000);
    // 异步事件流
    private static final Flux<Event> eventFlux = eventSink.asFlux();
    // 同步事件订阅器
    private static final MultiValueMap<Class<?>, SyncEventSubscriber> syncSubscribers = new LinkedMultiValueMap<>();
    // 异步事件异常处理器
    private static final Consumer<Throwable> asyncErrorHandler = t -> log.error("async event subscribe error", t);

    static {
        // 全局异常钩子处理
        Hooks.onErrorDropped(e -> log.error("Global Reactor onErrorDropped", e));
    }

    @Getter
    @RequiredArgsConstructor
    private static class EventSubscriberInfo {
        private final EventSubscriber subscriber;
        private final Class<?> eventType;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setApplicationContext(@NotNull ApplicationContext applicationContext) throws BeansException {
        List<EventSubscriberInfo> _asyncSubscribers = new ArrayList<>();
        MultiValueMap<Class<?>, SyncEventSubscriber> _syncSubscribers = new LinkedMultiValueMap<>();

        BiConsumer<EventSubscriber, Class<?>> subscriberConsumer = (subscriber, eventType) -> {
            if (subscriber instanceof SyncEventSubscriber) {
                _syncSubscribers.add(eventType, (SyncEventSubscriber) subscriber);
            } else {
                _asyncSubscribers.add(new EventSubscriberInfo(subscriber, eventType));
            }
        };
        // 从spring bean工厂获取订阅者进行注册订阅
        BeanDefinitionRegistry definitionRegistry = (BeanDefinitionRegistry) applicationContext;
        applicationContext.getBeansOfType(EventSubscriber.class).forEach((name, subscriber) -> {
            Type eventType = TypeUtil.getTypeArgument(subscriber.getClass());
            if (eventType instanceof Class) {
                subscriberConsumer.accept(subscriber, (Class<?>) eventType);
            } else {
                BeanDefinition beanDefinition = definitionRegistry.getBeanDefinition(name);
                if (beanDefinition instanceof AnnotatedBeanDefinition) {
                    AnnotatedBeanDefinition definition = (AnnotatedBeanDefinition) beanDefinition;
                    MethodMetadata factoryMethodMetadata = definition.getFactoryMethodMetadata();
                    if (factoryMethodMetadata != null) {
                        MergedAnnotation<EventBean> eventBean = factoryMethodMetadata.getAnnotations().get(EventBean.class);
                        Class<?> eventTypeClass = eventBean.getClass("value");
                        subscriberConsumer.accept(subscriber, eventTypeClass);
                    }
                }
            }
        });
        // 排序处理
        AnnotationAwareOrderComparator.sort(_asyncSubscribers);
        _syncSubscribers.forEach((k, v) -> AnnotationAwareOrderComparator.sort(v));
        // 添加异步事件订阅处理
        _asyncSubscribers.forEach(subscriber -> {
            eventFlux.ofType(subscriber.getEventType())
                    .publishOn(Schedulers.boundedElastic()) // 更高效的线程池
                    .subscribe(e -> {
                        try {
                            subscriber.getSubscriber().accept((Event) e);
                        } catch (Throwable t) {
                            asyncErrorHandler.accept(t);
                        }
                    });
        });
        // 添加同步事件订阅处理
        syncSubscribers.putAll(_syncSubscribers);
    }

    /**
     * 注册订阅, 自动获取事件类型
     */
    @SuppressWarnings("unchecked")
    public static <S extends EventSubscriber<E>, E extends Event> void subscribe(S subscriber) {
        subscribe(subscriber, (Class<E>) TypeUtil.getTypeArgument(subscriber.getClass()));
    }

    /**
     * 注册订阅, 指定事件类型（无法通过泛型获取到的情况, 需要指定事件类型）
     */
    public static <S extends EventSubscriber<E>, E extends Event> void subscribe(S subscriber, Class<E> eventType) {
        if (subscriber instanceof SyncEventSubscriber) {
            syncSubscribers.add(eventType, (SyncEventSubscriber) subscriber);
        } else {
            eventFlux.ofType(eventType)
                    .publishOn(Schedulers.boundedElastic()) // 更高效的线程池
                    .subscribe(e -> {
                        try {
                            subscriber.accept(e);
                        } catch (Throwable t) {
                            asyncErrorHandler.accept(t);
                        }
                    });
        }
    }

    /**
     * 发布事件 - 同步+异步订阅
     */
    public static <E extends Event> void publish(E event) {
        // 异步事件提交处理
        eventSink.emitNext(event, (signal, status) -> {
            if (status == Sinks.EmitResult.FAIL_NON_SERIALIZED) {
                // 处理并发冲突，此处选择重试
                return true;
            }
            if (status == Sinks.EmitResult.FAIL_OVERFLOW) {
                // 背压溢出
                log.error("Backpressure overflow handled.");
                return true;
            }
            return false;
        });
        // 同步事件处理
        publishSync(event);
    }

    /**
     * 发布事件 - 同步订阅
     */
    public static <E extends Event> void publishSync(E event) {
        Class<? extends Event> eventClass = event.getClass();
        syncSubscribers.forEach((eventType, syncSubscribers) -> {
            if (eventType.isAssignableFrom(eventClass)) {
                for (SyncEventSubscriber syncSubscriber : syncSubscribers) {
                    syncSubscriber.accept(event);
                }
            }
        });
    }
}
