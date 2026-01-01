package com.yunjivip.cloud.starter.provider.ibm.factory;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import com.ibm.cloud.sdk.core.security.IamAuthenticator;
import com.ibm.cloud.sdk.core.security.IamToken;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.ibm.client.IBMWebSocketClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * @author snh
 * @description: TODO IBM 客户端工厂
 * @date 2021/11/26
 */
@Slf4j
@Component
public class IBMClientFactory {


//    @Autowired
//    private IBMProperty ibmProperty;

//    @Autowired
//    private MessageConsumer messageConsumer;

    private ScheduledExecutorService service = Executors.newSingleThreadScheduledExecutor();

    private LoadingCache<String, IBMWebSocketClient> clientCache = CacheBuilder.newBuilder()
            //初始容量
            .initialCapacity(10)
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(30, TimeUnit.SECONDS)
            .expireAfterWrite(30, TimeUnit.SECONDS)
            .removalListener(this::removeListener)
            .build(new CacheLoader<String, IBMWebSocketClient>() {
                @Override
                public IBMWebSocketClient load(String key) throws Exception {
                    return null;
                }
            });


    private IamAuthenticator authenticator;

    private IamToken iamToken;

//    @PostConstruct
    public void initToken(){
        log.info("IBM Access token init....................");
//        authenticator=new IamAuthenticator.Builder()
//                .apikey(ibmProperty.asrApiKey)
//                //禁用SSL验证
//                .disableSSLVerification(true)
//                .build();
//        iamToken = authenticator.requestToken();
        if(iamToken==null){
//            log.error("IBM Access token get fail, Start retry.");
            //authenticator=new IamAuthenticator(ibmProperty.asrApiKey);
            authenticator.setDisableSSLVerification(true);
            iamToken=authenticator.requestToken();
        }
    }


    public void removeListener(RemovalNotification<String,IBMWebSocketClient> notification){
        log.info("回收IBM客户端连接, sid：{}",notification.getKey());
        IBMWebSocketClient value = notification.getValue();
    }

    /**
     * 获取token
     * @return
     */
    public String getToken(){
        log.info("获取IBM AccessToken");
        if(iamToken!=null && iamToken.isTokenValid()){
            return iamToken.getAccessToken();
        }
        if(iamToken==null || !iamToken.isTokenValid()){
            iamToken=authenticator.requestToken();
        }
        String accessToken=iamToken.getAccessToken();
        log.info("返回IBM AccessToken：{}",accessToken);
        return accessToken;
    }

    /**
     * sid 绑定客户端
     *
     * @param sid
     * @param vo
     */
    public IBMWebSocketClient tryBind(WsApiCodeEnum action, String sid) {
        synchronized (IBMClientFactory.class) {
            IBMWebSocketClient client = IBMWebSocketClient.webSocketClient(action, getToken());
            client.setSid(sid);
            service.scheduleAtFixedRate(client.schedule(), 0, 10, TimeUnit.MILLISECONDS);
            clientCache.put(sid, client);
            return client;
        }
    }

    /**
     * 获取绑定的客户端
     * @param sid
     * @return
     */
    public IBMWebSocketClient getTryBindClient(String sid){
        return clientCache.getIfPresent(sid);
    }
}
