package com.yunjivip.cloud.aspect;

import cn.hutool.core.text.StrBuilder;
import com.yunjivip.cloud.core.annotation.TakeTimeLog;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

/**
 * @author lihai
 * @create 2021-11-03 8:15 下午
 * @desc 切面统计方法耗时
 */
//@Aspect
//@Component
@Slf4j
public class TakeTimeAspect {

  ThreadLocal<Long> startTime = new ThreadLocal<>();

  /**
   * @Author face
   * @Description 定义切点
   * @Date 2021/11/3
   **/
  @Pointcut("@annotation(com.yunjivip.cloud.core.annotation.TakeTimeLog)")
  public void point() {
    //log.info("@Pointcut：定义切点...");
  }

  /**
   * @Author face
   * @Description 前置增强方法
   * @Date 2021/11/3
   **/
  @Before("point()")
  public void doBefore(JoinPoint joinPoint) {
    //log.info("@Before：前置增强...");
    long start = System.currentTimeMillis();
    startTime.set(start);
  }

  /**
   * @Author face
   * @Description 后置增强
   * @Date 2021/11/3
   **/
  @AfterReturning(returning = "ret", pointcut = "point()")
  public void doAfterReturning(Object ret) {
    //log.info("@AfterReturning：后置增强...");
  }

  /*
   * @Author face
   * @Description final增强
   * @Date 2021/11/3
   **/
  @After("@annotation(com.yunjivip.cloud.core.annotation.TakeTimeLog)")
  public void releaseResource(JoinPoint point) {
    try {
      log.info("@After：final增强,模拟释放资源...");
      StrBuilder desc = new StrBuilder();
      Description clsssAnnotation = this.getClassAnnotation(point,Description.class);
      if(clsssAnnotation !=null){
        desc.append(clsssAnnotation.value()).append("-");
      }
      TakeTimeLog methodAnnotation = this.getMethodAnnotation(point,TakeTimeLog.class);
      if(methodAnnotation != null){
        desc.append(methodAnnotation.value());
      }else{
        desc.append(point.getSignature().getDeclaringTypeName()).append(".").append(point.getSignature().getName());
      }
      long diff = System.currentTimeMillis() - startTime.get();
      log.info("切面工具统计:{},耗时:{}",desc,diff);
    } finally {
      startTime.remove();
    }
  }

  /**
   * @Author face
   * @Description 获取方法注解
   * @Date 2021/11/3
   **/
  private <T extends Annotation> T getMethodAnnotation(JoinPoint joinPoint, Class<T> clazz) {
    MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
    Method method = methodSignature.getMethod();
    return method.getAnnotation(clazz);
  }

  /**
   * @Author face
   * @Description 获取方法注解
   * @Date 2021/11/3
   **/
  private <T extends Annotation> T getClassAnnotation(JoinPoint joinPoint, Class<T> clazz) {
    return joinPoint.getTarget().getClass().getAnnotation(clazz);
  }
}
