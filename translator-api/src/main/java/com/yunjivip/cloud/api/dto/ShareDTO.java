package com.yunjivip.cloud.api.dto;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author John
 * @since 2021/9/28 16:38
 */
@Data
public class ShareDTO implements Serializable {

    private String orderNo;

    private String seq;

    private String dialogue;
    /**
     * 1 asr  语音速记  2  asr+tt  录音转写  3 asr+tt+tts 对话翻译
     */
    @NotNull
    private Integer type;

}
