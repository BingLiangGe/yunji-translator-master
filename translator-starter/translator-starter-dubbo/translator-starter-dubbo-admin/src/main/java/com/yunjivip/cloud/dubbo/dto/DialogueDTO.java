package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author John
 * @since 2021/9/27 14:33
 */
@Data
public class DialogueDTO implements Serializable {

    @NotBlank
    private String key;

}
