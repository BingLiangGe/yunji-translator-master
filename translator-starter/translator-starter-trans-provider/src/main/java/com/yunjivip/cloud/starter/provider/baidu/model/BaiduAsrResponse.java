package com.yunjivip.cloud.starter.provider.baidu.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/27
 */
@Data
public class BaiduAsrResponse implements Serializable {


    private Integer errNo;

    private String corpusNo;

    private String errMsg;

    private List<String> result;

    private String sn;
}
