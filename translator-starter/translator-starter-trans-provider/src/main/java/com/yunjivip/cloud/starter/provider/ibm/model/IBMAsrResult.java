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
public class IBMAsrResult implements Serializable {

    private boolean isFinal;

    private List<IBMAsrTranscript> alternatives;
}
