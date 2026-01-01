package com.yunjivip.cloud.core.event;

import org.springframework.beans.factory.support.AbstractBeanDefinition;
import org.springframework.context.annotation.Bean;
import org.springframework.core.annotation.AliasFor;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * EventBean 事件bean, 用在通过方法注册Bean上
 * <p>
 * Created by mike on 2025/04/16
 *
 * @see Bean
 */
@Bean
@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface EventBean {
    /**
     * 事件类型
     */
    Class<? extends Event> value() default Event.class;

    @AliasFor(annotation = Bean.class, attribute = "name")
    String[] name() default {};

    @AliasFor(annotation = Bean.class, attribute = "autowireCandidate")
    boolean autowireCandidate() default true;

    @AliasFor(annotation = Bean.class, attribute = "initMethod")
    String initMethod() default "";

    @AliasFor(annotation = Bean.class, attribute = "destroyMethod")
    String destroyMethod() default AbstractBeanDefinition.INFER_METHOD;
}
