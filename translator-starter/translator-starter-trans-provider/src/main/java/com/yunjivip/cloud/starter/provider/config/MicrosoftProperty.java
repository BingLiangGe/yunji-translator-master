package com.yunjivip.cloud.starter.provider.config;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.ReflectUtil;
import com.yunjivip.cloud.core.loadbalance.KeyInfo;
import com.yunjivip.cloud.core.loadbalance.KeyLoadBalancer;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import lombok.Getter;
import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.function.Supplier;


//@Data
@Component
public class MicrosoftProperty {
    //   //东亚
    public final static String region = "eastasia";
//    //日本
//public final static String region = "japaneast";
//    //美国东
//    public final static String region = "eastus";
//    //澳大利亚东
//    public final static String region = "australiaeast";
    @Autowired
    private MicrosoftConfig config;
    private static MicrosoftConfig.SpeechConfig speechConfig;
    private static volatile boolean isSpringEnv = false;
    private static BeanFactory beanFactory;
    @Getter
    private static KeyLoadBalancer ttsKeyLoadBalancer;
    @Getter
    private static KeyLoadBalancer asrKeyLoadBalancer;
    @Getter
    private static KeyLoadBalancer vtKeyLoadBalancer;

    @Autowired
    void setBeanFactory(BeanFactory beanFactory) {
        MicrosoftProperty.beanFactory = beanFactory;
    }

    @PostConstruct
    void init() {
        MicrosoftProperty.isSpringEnv = true;
        // 初始化 tts 负载均衡加载器
        MicrosoftProperty.ttsKeyLoadBalancer = KeyLoadBalancer.load(
                config.getTts().getApiKeys(), config.getTts().getConcurrency(),
                ReflectUtil.newInstance(config.getTts().getLoadBalanceStrategy()));
        // 初始化 asr 负载均衡加载器
        MicrosoftProperty.asrKeyLoadBalancer = KeyLoadBalancer.load(
                config.getAsr().getApiKeys(), config.getAsr().getConcurrency(),
                ReflectUtil.newInstance(config.getAsr().getLoadBalanceStrategy()));
        // 初始化 vt 负载均衡加载器
        MicrosoftProperty.vtKeyLoadBalancer = KeyLoadBalancer.load(
                config.getVt().getApiKeys(), config.getVt().getConcurrency(),
                ReflectUtil.newInstance(config.getVt().getLoadBalanceStrategy()));
        MicrosoftProperty.speechConfig = config.getUseSpeechConfig();
    }

    /**
     * 获取tts apiKey
     */
    public static synchronized KeyInfo getTtsApiKey() {
        if (!isSpringEnv) {
            return new KeyInfo(randomSpeechSecretKey.get());
        }
        if (!ObjectUtil.equal(speechConfig.getTts(), beanFactory.getBean(MicrosoftConfig.class).getTts())) {
            // nacos有刷新配置，重新初始化
            beanFactory.getBean(MicrosoftProperty.class).init();
        }
        return ttsKeyLoadBalancer.acquireKey();
    }

    /**
     * 获取asr apiKey
     */
    public static synchronized KeyInfo getAsrApiKey() {
        if (!isSpringEnv) {
            return new KeyInfo(randomSpeechSecretKey.get());
        }
        if (!ObjectUtil.equal(speechConfig.getAsr(), beanFactory.getBean(MicrosoftConfig.class).getAsr())) {
            // nacos有刷新配置，重新初始化
            beanFactory.getBean(MicrosoftProperty.class).init();
        }
        return asrKeyLoadBalancer.acquireKey();
    }

    /**
     * 获取vt apiKey
     */
    public static synchronized KeyInfo getVtApiKey() {
        if (!isSpringEnv) {
            return new KeyInfo(randomSpeechSecretKey.get());
        }
        if (!ObjectUtil.equal(speechConfig.getVt(), beanFactory.getBean(MicrosoftConfig.class).getVt())) {
            // nacos有刷新配置，重新初始化
            beanFactory.getBean(MicrosoftProperty.class).init();
        }
        return vtKeyLoadBalancer.acquireKey();
    }
}
