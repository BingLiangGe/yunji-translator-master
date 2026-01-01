package com.yunjivip.cloud.ws.gateway.model.request;

import cn.hutool.core.map.MapUtil;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.starter.provider.basic.AsrExtraParams;
import com.yunjivip.cloud.ws.gateway.model.response.CtResponse;
import com.yunjivip.cloud.ws.gateway.model.response.SatsResponse;
import lombok.Data;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

/**
 * Ct对话翻译请求对象
 * <p>
 * Created by mike on 2025/04/25
 *
 * @see BaseRequest
 */
@Getter
@Setter
public class CtRequest extends BaseRequest {
    /**
     * Api代码
     */
    private ApiCode apiCode;
    /**
     * 原始请求对象
     */
    private JSONObject request;
    /**
     * 转换后api请求对象
     */
    @JSONField(serialize = false)
    private ApiRequest apiRequest;
    /**
     * asr的格式
     */
    private String asrFormat;
    /**
     * ASR扩展参数
     */
    private AsrExtraParams extraParams;

    public CtResponse toResponse(String sid) {
        this.setSid(sid);
        CtResponse response = new CtResponse();
        response.setAction(WsApiCodeEnum.CT);
        response.setSeq(getSeq());
        response.setSid(sid);
        return response;
    }

    @Getter
    @RequiredArgsConstructor
    public enum ApiCode {
        create(Create.class), // 创建对话
        join(Join.class), // 加入对话
        leave(Leave.class), // 离开对话，继续接收消息
        end(End.class), // 结束对话
        lock(Lock.class), // 锁定对话
        unlock(Unlock.class), // 解锁对话
        addUser(AddUser.class), // 添加用户
        removeUser(RemoveUser.class), // 移除用户
        muteUser(MuteUser.class), // 静音用户
        unmuteUser(UnmuteUser.class), // 取消用户静音
        muteAllUser(MuteAllUser.class), // 将所有用户静音
        unmuteAllUser(UnmuteAllUser.class), // 取消所有用户静音
        message(Message.class), // 消息
        ;
        private final Class<? extends ApiRequest> apiClass;
    }

    public ApiRequest getApiRequest() {
        if (apiRequest != null) {
            return apiRequest;
        }
        if (MapUtil.isNotEmpty(request) && apiCode != null) {
            this.apiRequest = request.toJavaObject(apiCode.getApiClass());
            return this.apiRequest;
        }
        throw new BusinessException(ResponseStatus.BAD_REQUEST);
    }

    @Override
    public void validate() {
        if (getSeq() == null) {
            throw new BusinessException(ResponseStatus.BAD_REQUEST);
        }
        getApiRequest();
    }

    public interface ApiRequest {
        default <T> T cast(Class<T> clazz) {
            return clazz.cast(this);
        }
    }

    @Data
    public static class Message implements ApiRequest {
        private String type = "text"; // 消息类型：text、binary，默认文本消息
        private String content; // 消息内容
    }

    @Data
    public static class Create implements ApiRequest {
        private String conversationId; // 对话ID
        private Integer langId; // 语言ID
        private String nickname; // 昵称
    }

    @Data
    public static class Join implements ApiRequest {
        private String conversationId; // 对话ID
        private Integer langId; // 语言ID
        private String nickname; // 昵称
    }

    @Data
    public static class Leave implements ApiRequest {
    }

    @Data
    public static class End implements ApiRequest {
    }

    @Data
    public static class Lock implements ApiRequest {
    }

    @Data
    public static class Unlock implements ApiRequest {
    }

    @Data
    public static class AddUser implements ApiRequest {
        private String userId; // 用户ID
        private Integer langId; // 语言ID
        private String voiceSignature; // 语音签名
    }

    @Data
    public static class RemoveUser implements ApiRequest {
        private String userId; // 用户ID
    }

    @Data
    public static class MuteUser implements ApiRequest {
        private String userId; // 用户ID
    }

    @Data
    public static class UnmuteUser implements ApiRequest {
        private String userId; // 用户ID
    }

    @Data
    public static class MuteAllUser implements ApiRequest {
        private String userId; // 用户ID
    }

    @Data
    public static class UnmuteAllUser implements ApiRequest {
        private String userId; // 用户ID
    }
}
