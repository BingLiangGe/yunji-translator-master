package com.yunjivip.cloud.starter.provider.ai;

import com.yunjivip.cloud.starter.provider.ai.model.ChatResponse;
import lombok.Getter;

/**
 * AiException ai异常
 * <p>
 * Created by mike on 2025/04/17
 *
 * @see RuntimeException
 */
@Getter
public class AiException extends RuntimeException {

    private final ChatResponse errorResponse;

    public AiException(int code, Errors errors, String message) {
        this(String.valueOf(code), errors, message);
    }

    public AiException(String code, Errors errors, String message) {
        super(String.format("code: %s, type: %s. %s", code, errors, message));
        this.errorResponse = ChatResponse.error(code, errors, message);
    }
}
