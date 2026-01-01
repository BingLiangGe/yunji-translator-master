package com.yunjivip.cloud.ws.gateway.test.base;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ReflectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.core.utils.MD5;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.model.request.BaseRequest;
import com.yunjivip.cloud.ws.gateway.model.response.BaseResponse;
import com.yunjivip.cloud.ws.gateway.test.local.MicrophoneInput;
import com.yunjivip.cloud.ws.gateway.test.print.AsrStreamPrinter;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.File;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * WsTest
 * <p>
 * Created by mike on 2025/06/20
 */
@Slf4j(topic = "WsTest")
public class WsTest {

    private static final String APP_ID = "10007";
    private static final String API_KEY = "Bm2hgkBEeJ9iKsbO11UaM16592gRYUmi";

    public static BaseBuilder create() {
        return new BaseBuilder();
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    public static class BaseBuilder {
        // token登录，临时使用
        private String token;
        // 设备号登录，使用设备号获取token
        private String tag;
        // 设备号登录保存token到本地；过期自动重新获取
        private boolean store = true;
        // 环境
        private Env env;

        public BaseBuilder token(String token) {
            Assert.notBlank(token);
            this.token = token;
            return this;
        }

        public BaseBuilder tag(String tag) {
            Assert.notBlank(tag);
            this.tag = tag;
            return this;
        }

        public BaseBuilder noStore() {
            this.store = false;
            return this;
        }

        public BaseBuilder env(Env env) {
            this.env = env;
            return this;
        }

        public <R extends BaseRequest> WsRequest<R> request(Class<R> request) {
            return new WsRequest<>(this, request);
        }
    }

    public static class WsRequest<R extends BaseRequest> {
        private static final WsApiCodeEnum[] ASR_ACTIONS = {
                WsApiCodeEnum.ASR, WsApiCodeEnum.ATS, WsApiCodeEnum.AT, WsApiCodeEnum.SATS, WsApiCodeEnum.VT
        };
        // 基础构建对象
        private final BaseBuilder baseBuilder;
        // 请求对象
        private final R request;
        // apiCode
        private final WsApiCodeEnum action;
        // ASR从麦克风识别
        private Boolean asrFromMicrophone;
        // ASR识别文件路径
        private String asrFromFile;
        // 是否美化输出
        private boolean prettyPrint;
        // start
        private WsStep<R> wsStep;

        private WsRequest(BaseBuilder baseBuilder, Class<R> request) {
            this.baseBuilder = baseBuilder;
            this.request = ReflectUtil.newInstance(request);
            this.action = WsApiCodeEnum.getAction(StrUtil.subBefore(request.getSimpleName(), "Request", true));
        }

        public WsRequest<R> microphoneInput() {
            this.asrFromMicrophone = Boolean.TRUE;
            return this;
        }

        public WsRequest<R> fileInput(String asrFromFile) {
            this.asrFromFile = asrFromFile;
            return this;
        }

        public WsRequest<R> prettyPrint() {
            this.prettyPrint = true;
            return this;
        }

        public WsRequest<R> steps(WsStep<R> wsStep) {
            this.wsStep = wsStep;
            return this;
        }

        private boolean isAsrRequest() {
            return ArrayUtil.contains(ASR_ACTIONS, action);
        }

        @SneakyThrows
        public void execute() {
            boolean asrRequest = isAsrRequest();
            if (asrRequest) {
                Assert.isTrue(asrFromMicrophone == Boolean.TRUE || asrFromFile != null,
                        "请设置ASR拾音来源：麦克风或者音频文件");
            }
            Assert.notNull(wsStep, "ws请求处理不为空");

            Env env = baseBuilder.env;
            String token = baseBuilder.token;
            if (token == null) {
                token = getTokenFromLocalOrRemote(env, baseBuilder.tag, false, baseBuilder.store);
            }
            // 连接ws
            connect(token, text -> {
                if (asrRequest && prettyPrint) {
                    AsrStreamPrinter.receive(text);
                } else {
                    System.out.format("%s - %s\n", DateUtil.date().toString("HH:mm:ss.SSS"), text);
                }
            });
        }

        private void handleOnOpen(WebSocket webSocket) {
            request.setAction(action.name());
            request.setSeq(String.format("%s|%s|%s", action.name(), baseBuilder.tag, System.currentTimeMillis()));
            Optional.ofNullable(wsStep.start()).ifPresent(start -> start.accept(request));
            // asr start
            if (isAsrRequest()) {
                request.setFlag(FlagEnum.START.name());
                log.info("Send [start]: {}", request.toJSONString());
            } else {
                log.info("Send: {}", request.toJSONString());
            }
            webSocket.send(request.toJSONString());
            ThreadUtil.sleep(100);

            // doing
            boolean useOpus = StrUtil.equalsIgnoreCase("opus", BeanUtil.getProperty(request, "asrFormat"));
            if (asrFromMicrophone == Boolean.TRUE) {
                // 从麦克风识别
                MicrophoneInput.start(bytes -> {
                    if (useOpus) {
                        bytes = MicrophoneInput.OPUS_ENCODER.encode(bytes);
                    }
                    webSocket.send(ByteString.of(bytes));
                });
            } else {
                // 从音频文件识别
                byte[] bytes = FileUtil.readBytes(asrFromFile);
                int filePos = 0;
                while (filePos < bytes.length) {
                    int copyLength = Math.min(bytes.length - filePos, 40);
                    byte[] audio = Arrays.copyOfRange(bytes, filePos, filePos + copyLength);
                    filePos += copyLength;
                    webSocket.send(ByteString.of(audio));
                    ThreadUtil.sleep(10);
                }
            }

            // asr end
            if (isAsrRequest()) {
                Optional.ofNullable(wsStep.end()).ifPresent(end -> end.accept(request));
                request.setFlag(FlagEnum.END.name());
                log.info("Send [end]");
                webSocket.send(request.toJSONString());
            }
        }

        private void connect(String token, Consumer<String> onMessage) {
            Env env = baseBuilder.env;
            OkUtil.instance(env.getWsUrl())
                    .header("token", token)
                    .method(HttpMethod.WS)
                    .initWs(getWsListener(ws -> ThreadUtil.execAsync(() -> handleOnOpen(ws)),
                            onMessage, (ws, response) -> {
                                ResponseStatus responseStatus = ResponseStatus.ofValue(response.getCode());
                                if (responseStatus == ResponseStatus.UNAUTHORIZED) {
                                    ws.close(1000, null);
                                    String _token = getTokenFromLocalOrRemote(env, baseBuilder.tag, true, baseBuilder.store);
                                    log.info("重新鉴权获取token");
                                    connect(_token, onMessage);
                                }
                            }));
        }
    }

    private static String getTokenFromLocalOrRemote(Env env, String tag, boolean forceRemote, boolean storeLocal) {
        // token缓存文件位置：~/.translator/tokens.json
        File file = FileUtil.file(FileUtil.getUserHomePath(), ".translator", "tokens.json");
        JSONObject tokens = null;
        if (!forceRemote && FileUtil.isNotEmpty(file)) {
            tokens = JSON.parseObject(FileUtil.readUtf8String(file));
            JSONObject envTokens;
            JSONObject tokenInfo;
            if (MapUtil.isNotEmpty(tokens) && MapUtil.isNotEmpty(envTokens = tokens.getJSONObject(tag))) {
                if (MapUtil.isNotEmpty(tokenInfo = envTokens.getJSONObject(env.getUseEnv()))) {
                    try {
                        String token = tokenInfo.getString("token");
                        JWTUtil.checkToken(token); // 检测token是否过期
                        return token;
                    } catch (Exception e) {
                        log.error("token check error: {}", e.getMessage());
                    }
                }
            }
        }
        String salt = System.currentTimeMillis() + "";
        String json = OkUtil.instance(env.getGatewayUrl() + "/auth/sdk/sign")
                .method(HttpMethod.POST)
                .params("appId", APP_ID)
                .params("tag", tag)
                .params("salt", salt)
                .params("sign", MD5.MD5Encode(APP_ID + salt + tag + API_KEY))
                .params("scene", "WEB")
                .jsonPost()
                .execute();
        JSONObject tokenInfo = (JSONObject) JSONPath.extract(json, "$.data.funcToken");
        // 保存token到本地文件
        if (storeLocal) {
            tokens = Optional.ofNullable(tokens).orElseGet(JSONObject::new);
            JSONObject useEnv = Optional.ofNullable(tokens.getJSONObject(env.getUseEnv()))
                    .orElseGet(JSONObject::new)
                    .fluentPut(env.getUseEnv(), tokenInfo);
            tokens.put(tag, useEnv);
            FileUtil.writeUtf8String(tokens.toString(SerializerFeature.PrettyFormat), file);
        }
        return tokenInfo.getString("token");
    }

    @SuppressWarnings("all")
    private static WebSocketListener getWsListener(Consumer<WebSocket> doOnOpen, Consumer<String> onMessage, BiConsumer<WebSocket, BaseResponse> onError) {
        return new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                AsrStreamPrinter.startTime = System.currentTimeMillis();
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                if (JSONUtil.isJson(text)) {
                    BaseResponse response = JSON.parseObject(text, BaseResponse.class);
                    if (Objects.equals(response.getCode(), 0) && "建立连接成功！".equals(response.getMsg())) {
                        doOnOpen.accept(webSocket);
                    } else if (!Objects.equals(response.getCode(), 0)) {
                        System.err.format("%s - %s\n", DateUtil.date().toString("HH:mm:ss.SSS"), text);
                        onError.accept(webSocket, response);
                        return;
                    }
                }
                onMessage.accept(text);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                log.info("Ws onMessage Binary. bytes: {}", bytes.size());
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                log.info("Ws onClosing. code: {}, reason: {}", code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                log.info("Ws onClosed. code: {}, reason: {}", code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                Throwable cause = ExceptionUtil.getRootCause(t);
                String errorMsg = Optional.ofNullable(cause.getMessage()).map(msg -> {
                    return cause.getClass().getName() + ": " + msg;
                }).orElseGet(() -> cause.getClass().getName());
                log.error("Ws onFailure. {}", errorMsg);
                webSocket.close(1001, errorMsg);
            }
        };
    }
}
