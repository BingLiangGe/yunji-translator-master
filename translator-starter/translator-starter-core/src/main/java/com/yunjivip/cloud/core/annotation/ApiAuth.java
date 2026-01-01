package com.yunjivip.cloud.core.annotation;

import java.lang.annotation.*;

/**
 * 授权信息注解
 *
 * @author: X-TAN
 * @date: 2021-05-05 19:03
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface ApiAuth {

    String value() default "";

}
