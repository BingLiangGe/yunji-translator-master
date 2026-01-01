package com.yunjivip.cloud.ws.gateway.test.dto;

import lombok.Data;

/**
 * @author cyr
 * @date 2021/8/9
 */
@Data
public class Tts {
    private String seq;
    private int to;
    private String action;
    private String data;
    private String format;
    private String returnDataType;
}
