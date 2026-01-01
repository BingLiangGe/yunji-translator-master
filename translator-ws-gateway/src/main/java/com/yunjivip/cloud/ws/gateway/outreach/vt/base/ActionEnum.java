package com.yunjivip.cloud.ws.gateway.outreach.vt.base;

import lombok.Getter;

@Getter
public enum ActionEnum {
    INIT("init", "初始化"),
    CLOST("close", "关闭"),
    DOINT("doing", "识别");
    private String action;
    private String description;

    ActionEnum(String action, String description) {
        this.action = action;
        this.description = description;
    }
}
