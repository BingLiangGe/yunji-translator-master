package com.yunjivip.cloud.ws.gateway.outreach.ct;

import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalNotification;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.basic.ct.ConversationApi;
import com.yunjivip.cloud.starter.provider.callback.TransCTCallback;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftCTServer;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.ct.base.CtService;
import lombok.extern.slf4j.Slf4j;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * MicrosoftCtServiceImpl 微软ct服务实现类
 * <p>
 * Created by mike on 2025/04/25
 *
 * @see CtService
 */
@Slf4j
@Service
public class MicrosoftCtServiceImpl implements CtService, TransCTCallback {
    private final LoadingCache<String, MicrosoftCTServer> ctInstanceCache = CacheBuilder.newBuilder()
            .maximumSize(Integer.MAX_VALUE)
            .expireAfterAccess(180, TimeUnit.SECONDS)
            .removalListener(this::closeSever)
            .build(new CacheLoader<String, MicrosoftCTServer>() {
                @Override
                public MicrosoftCTServer load(@NotNull String key) {
                    return null;
                }
            });
    private static final String DISCONNECT = "disconnect";
    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private MessageConsumer messageConsumer;

    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, CtRequest request, CtChannelSelectorVO vo) {
        String sid = request.getSid();
        if (flag == FlagEnum.START) {
            CtRequest.ApiRequest apiRequest = request.getApiRequest();
            boolean creator = false; String conversationId; String nickname = null;
            if (request.getApiCode() == CtRequest.ApiCode.create) {
                creator = true;
                CtRequest.Create create = apiRequest.cast(CtRequest.Create.class);
                conversationId = create.getConversationId();
                nickname = create.getNickname();
            } else {
                CtRequest.Join join = apiRequest.cast(CtRequest.Join.class);
                conversationId = join.getConversationId();
                nickname = join.getNickname();
            }
            TransLangSupportVO from = vo.getFrom();
            ctInstanceCache.put(sid, new MicrosoftCTServer(MicrosoftCTServer.CtConfig.create().sid(sid)
                    .creator(creator).conversationId(conversationId).nickname(nickname)
                    .fromLangId(from.getLangId()).fromLangCode(from.getLanguageCode())
                    .asrLangMap(vo.getLangMap())
                    .callback(this)));
        } else if (flag == FlagEnum.END) {
            ctInstanceCache.invalidate(sid);
        }
    }

    @Override
    public void doing(WsApiCodeEnum action, CtRequest request) {
        MicrosoftCTServer server = ctInstanceCache.getIfPresent(request.getSid());
        if (server != null) {
            CtRequest.ApiRequest apiRequest = request.getApiRequest();
            ConversationApi conversationApi = server.getConversationApi();
            if (request.getApiCode() == CtRequest.ApiCode.leave) {
                conversationApi.leaveConversation();
            } else if (request.getApiCode() == CtRequest.ApiCode.lock) {
                conversationApi.lockConversation();
            } else if (request.getApiCode() == CtRequest.ApiCode.unlock) {
                conversationApi.unlockConversation();
            } else if (request.getApiCode() == CtRequest.ApiCode.addUser) {
                CtRequest.AddUser addUser = apiRequest.cast(CtRequest.AddUser.class);
                conversationApi.addUser(addUser.getUserId(), addUser.getLangId(), addUser.getVoiceSignature());
            } else if (request.getApiCode() == CtRequest.ApiCode.removeUser) {
                CtRequest.RemoveUser removeUser = apiRequest.cast(CtRequest.RemoveUser.class);
                conversationApi.removeUser(removeUser.getUserId());
            } else if (request.getApiCode() == CtRequest.ApiCode.muteUser) {
                CtRequest.MuteUser muteUser = apiRequest.cast(CtRequest.MuteUser.class);
                conversationApi.muteUser(muteUser.getUserId());
            } else if (request.getApiCode() == CtRequest.ApiCode.unmuteUser) {
                CtRequest.UnmuteUser unmuteUser = apiRequest.cast(CtRequest.UnmuteUser.class);
                conversationApi.unmuteUser(unmuteUser.getUserId());
            } else if (request.getApiCode() == CtRequest.ApiCode.muteAllUser) {
                conversationApi.muteAllUser();
            } else if (request.getApiCode() == CtRequest.ApiCode.unmuteAllUser) {
                conversationApi.unmuteAllUser();
            } else if (request.getApiCode() == CtRequest.ApiCode.message) {
                CtRequest.Message message = apiRequest.cast(CtRequest.Message.class);
                if (StrUtil.equals(message.getType(), "text")) {
                    conversationApi.sendTextMessage(message.getContent());
                }
            }
        }
    }

    @Override
    public void doing(String sid, byte[] bytes) {
        MicrosoftCTServer server = ctInstanceCache.getIfPresent(sid);
        if (server != null) {
            server.write(bytes);
        }
    }

    @Override
    public void callback(WsApiCodeEnum action, MessageInfo messageInfo) {
        ctInstanceCache.getIfPresent(messageInfo.getSid()); // 刷新存活时间

        ResponseStatus responseStatus = messageInfo.getResponseStatus();
        if (responseStatus == ResponseStatus.SERVER_DISCONNECT) {
            try {
                BaseRequest request = sessionCache.getRequestBySid(messageInfo.getSid());
                FlagEnum flag = Optional.ofNullable(request).map(BaseRequest::getFlag).map(FlagEnum::getFlag).orElse(null);
                if (flag == FlagEnum.END) {
                    ThreadUtil.sleep(50); // 延迟发送客户端断开消息，便于客户端处理
                    messageInfo.setResponseStatus(ResponseStatus.CLIENT_DISCONNECT); // 客户端主动断开
                    messageConsumer.consumer(messageInfo);
                } else {
                    Boolean disconnected = Optional.ofNullable(request)
                            .map(r -> r.getAttributes().getBooleanValue(DISCONNECT)).orElse(null);
                    if (disconnected == Boolean.FALSE) { // 第一次进来，发送断开消息。第二次进这里不发消息
                        request.getAttributes().put(DISCONNECT, Boolean.TRUE); // 已断开完成
                        messageConsumer.consumer(messageInfo);
                    } else if (disconnected != Boolean.TRUE) {
                        if (messageInfo.getCauseBySessionStopped() != Boolean.TRUE) {
                            messageInfo.setResponseStatus(ResponseStatus.ASR_NOT_FOUND); // 异常断开连接
                        }
                        messageConsumer.consumer(messageInfo);
                    }
                }
            } finally {
                ctInstanceCache.invalidate(messageInfo.getSid()); // 销毁实例
            }
        } else {
            messageConsumer.consumer(messageInfo); // 正常数据处理
        }
    }

    private void closeSever(RemovalNotification<String, MicrosoftCTServer> notification) {
        if (notification != null && notification.getValue() != null) {
            String sid = notification.getKey();
            log.info("微软CT对话翻译-关闭资源，sid: {}", sid);
            try {
                notification.getValue().close();
            } catch (Exception e) {
                log.error("微软CT对话翻译-关闭失败, sid: {}", sid, e);
            }
        }
    }
}
