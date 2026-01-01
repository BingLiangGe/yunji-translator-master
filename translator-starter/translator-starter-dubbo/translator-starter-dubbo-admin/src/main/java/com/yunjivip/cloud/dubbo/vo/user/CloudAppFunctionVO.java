package com.yunjivip.cloud.dubbo.vo.user;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@Data
public class CloudAppFunctionVO implements Serializable {

    /**
     * 功能ID
     */
    private Long funcId;


    /**
     * 功能代码：ASR/TT/TTS/ATS
     */
    private String funcCode;

    /**
     * 功能名称：语音识别/文本翻译/语音合成/对话翻译
     */
    private String funcName;


    /**
     * 功能描述
     */
    private String funcDesc;

    /**
     * 备注
     */
    private String remarks;

}
