package com.yunjivip.cloud.core.event;

import java.util.EventObject;

/**
 * Event 事件
 * <p>
 * Created by mike on 2025/04/15
 *
 * @see EventObject
 */
public abstract class Event extends EventObject {

    private final long timestamp;

    public Event(Object source) {
        super(source);
        this.timestamp = System.currentTimeMillis();
    }

    public final long getTimestamp() {
        return this.timestamp;
    }
}
