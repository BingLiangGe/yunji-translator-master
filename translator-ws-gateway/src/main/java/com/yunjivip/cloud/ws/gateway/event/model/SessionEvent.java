package com.yunjivip.cloud.ws.gateway.event.model;

import com.yunjivip.cloud.core.event.Event;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import lombok.Getter;

/**
 * SessionEvent session事件
 * <p>
 * Created by mike on 2025/03/02
 *
 * @see Event
 */
@Getter
public class SessionEvent extends Event {

    public static final String OPEN = "open";
    public static final String MESSAGE_TEXT = "message_text";
    public static final String MESSAGE_BINARY = "message_binary";
    public static final String CLOSE = "close";
    public static final String ERROR = "error";

    private final String eventType;
    private final Object[] args;

    public SessionEvent(Session session, String eventType, Object... args) {
        super(session);
        this.eventType = eventType;
        this.args = args;
    }

    public Session getSession() {
        return (Session) getSource();
    }

    public boolean isOnOpen() {
        return OPEN.equals(eventType);
    }

    public boolean isOnMessage() {
        return MESSAGE_TEXT.equals(eventType);
    }

    public boolean isOnBinary() {
        return MESSAGE_BINARY.equals(eventType);
    }

    public boolean isOnClose() {
        return CLOSE.equals(eventType);
    }

    public boolean isOnError() {
        return ERROR.equals(eventType);
    }
}
