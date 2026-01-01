package com.yunjivip.cloud.starter.provider.ibm.model;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/1
 */
@Data
public class IBMAsrResponse implements Serializable {

    private String error;

    private String state;

    private Integer resultIndex;

    private List<IBMAsrResult> results;

}
