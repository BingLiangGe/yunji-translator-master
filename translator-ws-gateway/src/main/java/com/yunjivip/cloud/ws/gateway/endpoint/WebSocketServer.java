package com.yunjivip.cloud.ws.gateway.endpoint;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.hzh.natives.opus.OpusException;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.enums.WsUseSceneEnum;
import com.yunjivip.cloud.core.event.EventBus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.core.exceptions.UnsupportedMediaTypeException;
import com.yunjivip.cloud.core.model.AuthCache;
import com.yunjivip.cloud.core.model.DeviceVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.gateway.token.TokenTools;
import com.yunjivip.cloud.gateway.token.TokenToolsJavaUtils;
import com.yunjivip.cloud.starter.websocket.annotation.*;
import com.yunjivip.cloud.starter.websocket.pojo.CloseReason;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.DeviceComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCache;
import com.yunjivip.cloud.ws.gateway.components.cache.SessionCaches;
import com.yunjivip.cloud.ws.gateway.components.factory.WsHandlerFactory;
import com.yunjivip.cloud.ws.gateway.event.model.SessionEvent;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.response.AsrResponse;
import com.yunjivip.cloud.ws.gateway.utils.IPUtilts;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.http.HttpHeaders;
import io.netty.handler.codec.http.websocketx.PingWebSocketFrame;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.Optional;

/**
 * WS服务类
 */
@Slf4j
@Service
@ServerEndpoint(corsAllowCredentials = "true", corsOrigins = "*",
        // 读空闲时发送ping、读写都空闲时关闭ws连接
        readerIdleTimeSeconds = "1", allIdleTimeSeconds = "3"
)
public class WebSocketServer {

    @Autowired
    private SessionCache sessionCache;
    @Autowired
    private WsHandlerFactory handlerFactory;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private DeviceComponent deviceComponent;
    @Value("${spring.profiles.active}")
    private String env;

    /**
     * @Description WebSocket连接进入时监听
     **/
    @BeforeHandshake
    public void onOpenBeforeHandShake(Session session, HttpHeaders headers, @RequestParam("token") String token, @RequestParam("tag") String tag, @RequestParam("taskNo") String taskNo, @RequestParam("tokenVersion") String tokenVersion) {
        tag = Optional.ofNullable(StringUtils.isNotBlank(tag) ? tag : headers.get("tag")).orElse("");
        taskNo = StringUtils.isNotBlank(taskNo) ? token : headers.get("taskNo");
        token = StringUtils.isNotBlank(token) ? token : headers.get("token");
        tokenVersion = StringUtils.isNotBlank(tokenVersion) ? tokenVersion : headers.get("tokenVersion");
        log.info("WebSocket连接进入时监听,连接建立请求,tokenVersion:{},tag:{},taskNo:{},token:{}", tokenVersion, tag, taskNo, token);
        try {
            handleCommand(session, headers, tokenVersion, token, tag, taskNo);
        } catch (Exception e) {
            log.error("WebSocket连接进入时监听,WebSocket握手异常,tag:{}", tag, e);
            sendResponse(session, tokenVersion, ResponseStatus.INTERNAL_SERVER_ERROR, "WebSocket握手异常");
        }
    }

    private String getToken(Session session, String tokenVersion, String token) {
        // 如果是测试环境
        if ("dev".equals(env) && "dev".equals(tokenVersion)
                || "test".equals(env) && "test".equals(tokenVersion)) {
            return token;
        }
        // 尝试从token里面获取是否存在场景
        String scene = null;
        try {
            scene = JWTUtil.getClaim(token, "scene").toString();
        } catch (Exception e) {
        }
        session.setAttribute("scene", scene);
        // 判断场景符合预期直接返回token
        if (WsUseSceneEnum.WEB.eq(scene)) {
            return token;
        }
        // 走token解密
        byte[] decoder;
        if (StrUtil.equals(System.getenv("DEBUG"), "true")) {
            decoder = TokenToolsJavaUtils.decode(token).getBytes(StandardCharsets.UTF_8);
        } else {
            if (EmptyUtils.isEmpty(tokenVersion)) {
                decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 1);
            } else {
                decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 0);
            }
        }
        if (decoder == null) {
            return null;
        }
        String decoderToken = new String(decoder, StandardCharsets.UTF_8).trim();
        log.info("解密后token -> {}", decoderToken);
        return decoderToken;
    }


    private void handleCommand(Session session, HttpHeaders headers, String tokenVersion, String token, String tag, String taskNo) {
        if (StringUtils.isBlank(token)) {
            sendResponse(session, tokenVersion, ResponseStatus.BAD_REQUEST, "token不能为空");
            return;
        }
        String originToken = getToken(session, tokenVersion, token);
        if (StringUtils.isBlank(originToken)) {
            sendResponse(session, tokenVersion, ResponseStatus.BAD_REQUEST, "token解析失败");
            return;
        }
        String userId;
        String appId;
        String func;
        Integer regionId;
        try {
            func = JWTUtil.getClaim(originToken, "func").toString();
            appId = JWTUtil.getClaim(originToken, "appId").toString();
            userId = JWTUtil.getClaim(originToken, "userId").toString();
            regionId = Convert.toInt(JWTUtil.getClaim(originToken, "regionId"));
            log.info("WebSocket连接进入时监听,解析新版本Token信息,userId:{},appId:{},func:{},tag:{}", userId, appId, func, tag);
        } catch (Exception e) {
            try {
                log.error("WebSocket连接进入时监听,请求解析Token异常，则重新判定为老的版本Token:{}", token);
                JWTUtil.checkToken(token);
                String appBizId = JWTUtil.getClaim(token, "appBizId").toString();
                tag = StringUtils.isBlank(tag) ? JWTUtil.getClaim(token, "tag").toString() : tag;
                session.setAttribute("appBizId", appBizId);
                session.setAttribute("tag", tag);
                session.setAttribute("ip", IPUtilts.getClientIp(session, headers));
                log.info("WebSocket连接进入时监听,解析老版本Token信息,appBizId:{},tag:{}", appBizId, tag);
                return;
            } catch (Exception oldE) {
                sendResponse(session, tokenVersion, ResponseStatus.BAD_REQUEST, "解析老版本token异常");
                return;
            }
        }
        tag = StringUtils.isBlank(tag) ? JWTUtil.getClaim(originToken, "tag").toString() : tag;
        tag = StrUtil.subBefore(tag, "ble", true); // 翻译盘设备校验先去除后缀ble
        // 校验设备是否存在
        DeviceVo deviceVo = deviceComponent.getByDeviceTag(tag);
        if (deviceVo == null || !deviceVo.isActiveUse()) {
            sendResponse(session, tokenVersion, ResponseStatus.DEVICE_NOT_ACTIVATED, "设备未激活");
            return;
        }
        // 校验渠道是否发送变更
        if (regionId != null && !Objects.equals(regionId, deviceVo.getRegionId())) {
            log.warn("渠道已变更, token失效. 原regionId: {}, 现regionId: {}", regionId, deviceVo.getRegionId());
            sendResponse(session, tokenVersion, ResponseStatus.UNAUTHORIZED, "渠道已变更, token失效");
            return;
        }
        Object o;
        if (StringUtils.isBlank(taskNo)) {
            o = redisTemplate.opsForValue().get(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN, appId, userId));
        } else {
            o = redisTemplate.opsForValue().get(String.format("%s:%s", RedisPrefixKey.RECORDING_TO_TEXT_TOKEN, taskNo));
        }
        if (o == null) {
            sendResponse(session, tokenVersion, ResponseStatus.UNAUTHORIZED, "token失效");
            return;
        }
        if (!StringUtils.equals(originToken, ((String) o).trim())) {
            sendResponse(session, tokenVersion, ResponseStatus.UNAUTHORIZED, "token验证失败");
            return;
        }
        session.setAttribute("appId", JWTUtil.getClaim(originToken, "appId"));
        session.setAttribute("userId", JWTUtil.getClaim(originToken, "userId"));
        session.setAttribute("tag", tag);
        session.setAttribute("ip", IPUtilts.getClientIp(session, headers));
        // 设备认证信息缓存
        AuthCache authCache = (AuthCache) redisTemplate.opsForValue()
                .get(String.format("%s:%s:%s", RedisPrefixKey.APP_AUTH_TOKEN_INFO, appId, userId));
        if (authCache != null) {
            session.setAttribute(Session.AUTH_CACHE, authCache);
        }
        // 设备配置
        JSONObject deviceConfig = deviceComponent.getDeviceConfig(tag);
        log.info("设置设备配置到Session。tag: {}, {}", tag, deviceConfig);
        session.setAttribute(Session.DEVICE_CONFIG, deviceConfig);
    }

    /**
     * WebSocket字符串消息通讯监听，当接收到字符串消息时
     */
    @OnMessage
    public void onMessage(Session session, String message) {
        BaseRequest request;
        if ("PING".equalsIgnoreCase(message)) {
            session.sendText("PONG");
            return;
        }
        if (StrUtil.isBlank(message) || !isJson(message)) {
            return;
        }
        try {
            request = JSON.parseObject(message, BaseRequest.class);
            EventBus.publish(new SessionEvent(session, SessionEvent.MESSAGE_TEXT, request, message));
            handlerFactory.route(WsApiCodeEnum.getAction(request.getAction())).messageHandler(session, message);
        } catch (BusinessException e) {
            String msg = AsrResponse.fail(e.getCode(), e.getMsg(), message);
            session.sendText(msg);
            log.error("WebSocket字符串消息通讯监听，出现业务异常：{}", msg, e);
        } catch (UnsupportedMediaTypeException e) {
            String msg = AsrResponse.fail(ResponseStatus.UNSUPPORTED_MEDIA_TYPE.value(), e.getMessage(), message);
            session.sendText(msg);
            log.error("WebSocket字符串消息通讯监听，不支持的音频类型异常：{}", msg, e);
        } catch (InnerException e) {
            String msg = AsrResponse.fail(ResponseStatus.SERVICE_UNAVAILABLE, message);
            session.sendText(msg);
            log.error("WebSocket字符串消息通讯监听，出现自定义业务异常：{}", msg, e);
        } catch (Exception e) {
            String msg = AsrResponse.fail(ResponseStatus.INTERNAL_SERVER_ERROR, message);
            session.sendText(msg);
            log.error("WebSocket字符串消息通讯监听，出现系统异常：{}", msg, e);
        }
    }

    /**
     * WebSocket二进制消息通讯监听
     */
    @OnBinary
    public void onBinary(Session session, ByteBuf byteBuf) {
        BaseRequest request = null;
        try {
            request = sessionCache.getBaseRequest(session.id().asLongText());
            if (Objects.isNull(request)) {
                // session.sendText(AsrResponse.failAsr(ResponseStatus.ASR_NOT_FOUND).toJSONString());
                return;
            }
            EventBus.publishSync(new SessionEvent(session, SessionEvent.MESSAGE_BINARY, request, byteBuf));
            handlerFactory.route(WsApiCodeEnum.getAction(request.getAction())).binaryHandler(request.getSid(), byteBuf);
        } catch (BusinessException e) {
            String message = AsrResponse.fail(e.getCode(), e.getMsg(), JSON.toJSONString(request));
            session.sendText(message);
            log.error(String.format("WebSocket二进制消息通讯监听，出现业务异常：%s", message), message, e);
        } catch (InnerException e) {
            String message = AsrResponse.fail(ResponseStatus.SERVICE_UNAVAILABLE, JSON.toJSONString(request));
            session.sendText(message);
            log.error(String.format("WebSocket二进制消息通讯监听，出现自定义业务异常：%s", message), message, e);
        } catch (OpusException e) {
            String message = AsrResponse.fail(ResponseStatus.AUDIO_DECODE_FAIL, JSON.toJSONString(request));
            session.sendText(message);
            log.error(String.format("WebSocket二进制消息通讯监听，Opus解码异常：%s", message), message, e);
        } catch (Exception e) {
            String message = AsrResponse.fail(ResponseStatus.INTERNAL_SERVER_ERROR, JSON.toJSONString(request));
            session.sendText(message);
            log.error("WebSocket二进制消息通讯监听，出现系统异常：{}", message, e);
        } finally {
            ReferenceCountUtil.safeRelease(byteBuf);
        }
    }

    /**
     * WebSocket连接建立监听,校验通过，发送连接建立成功消息，当有新的WebSocket连接完成时
     */
    @OnOpen
    public void onOpen(Session session, HttpHeaders headers, @RequestParam String token) {
        try {
            Integer responseStatus = session.getAttribute("responseStatus");
            if (ObjectUtils.isNotEmpty(responseStatus)) {
                session.sendText(Response.fail(responseStatus, session.getAttribute("message")).toJSONString());
                session.close();
            } else {
                log.info("WebSocket连接成功, tag: {}, sessionId={}", session.getTag(), session.id().asLongText());
                session.setAttribute(Session.CONNECTED_TIME, System.currentTimeMillis()); // 设置建立连接时间
                session.sendText(Response.okMessage("建立连接成功！").toJSONString());
                SessionCaches.putSession(session);
                EventBus.publish(new SessionEvent(session, SessionEvent.OPEN, headers, token));
            }
        } catch (Exception e) {
            session.sendText(Response.fail(ResponseStatus.INTERNAL_SERVER_ERROR).toJSONString());
            log.error("WebSocket连接建立监听，出现系统异常", e);
            session.close();
        }
    }

    /**
     * WebSocket退出监听,当有WebSocket连接关闭时
     */
    @OnClose
    public void onClose(Session session) {
        try {
            session.setAttributeIfAbsent(Session.CLOSE_REASON, CloseReason.CLIENT_CLOSED);
            session.setAttributeIfAbsent(Session.CLOSE_TIME, System.currentTimeMillis());
            log.info("WebSocket关闭连接, tag: {}, closeReason: {}, sessionId={}",
                    session.getTag(), session.getAttribute(Session.CLOSE_REASON), session.id().asLongText());
            EventBus.publish(new SessionEvent(session, SessionEvent.CLOSE));
        } catch (Exception e) {
            log.error("WebSocket关闭监听，异常", e);
        } finally {
            SessionCaches.cleanSession(session);
        }
    }

    /**
     * WebSocket异常监听,当有WebSocket抛出异常时
     */
    @OnError
    public void onError(Session session, Throwable e) {
        try {
            log.error("socket 异常, tag: {}, sessionId: {}", session.getTag(), session.id().asLongText(), e);
            session.setAttribute(Session.CLOSE_REASON, CloseReason.ERROR);
            EventBus.publish(new SessionEvent(session, SessionEvent.ERROR, e));
            if (!StrUtil.equals(System.getenv("DEBUG"), "true")) {
                session.close();
            }
        } catch (Exception ex) {
            log.error("WebSocket异常监听，异常", ex);
        }
    }

    /**
     * WebSocket事件监听,当接收到Netty的事件时
     */
    @OnEvent
    public void onEvent(Session session, Object evt) {
        try {
            if (evt instanceof IdleStateEvent) {
                IdleStateEvent idleStateEvent = (IdleStateEvent) evt;
                switch (idleStateEvent.state()) {
                    case READER_IDLE:
                        session.send(new PingWebSocketFrame());
                        break;
                    case WRITER_IDLE:
                        break;
                    case ALL_IDLE:
                        session.close(CloseReason.CLIENT_IDLE);
                        break;
                    default:
                        break;
                }
            }
        } catch (Exception e) {
            log.error("WebSocket事件监听异常", e);
        }
    }

    private void sendResponse(Session session, String tokenVersion, ResponseStatus responseStatus, String message) {
        log.error("WebSocket连接失败,tokenVersion:{},message:{}", tokenVersion, message);
        session.setAttribute("message", message);
        session.setAttribute("responseStatus", responseStatus.value());
    }

    public boolean isJson(String message) {
        try {
            JSON.parseObject(message);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

}
