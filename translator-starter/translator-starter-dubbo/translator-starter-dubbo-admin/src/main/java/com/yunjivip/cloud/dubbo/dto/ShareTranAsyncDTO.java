package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author John
 * @since 2021/9/26 16:50
 */
@Data
public class ShareTranAsyncDTO implements Serializable {

    @NotBlank
    private String key;

}
