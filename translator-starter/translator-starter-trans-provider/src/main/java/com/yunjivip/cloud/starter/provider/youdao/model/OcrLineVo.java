package com.yunjivip.cloud.starter.provider.youdao.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.io.Serializable;

@Data
public class OcrLineVo implements Serializable {

    private String text;

//    private String lang;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String boundingBox;
}
