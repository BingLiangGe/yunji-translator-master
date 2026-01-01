package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.List;

/**
 * @author John
 * @since 2021/9/26 21:52
 */
@Data
public class AsrRecordDTO implements Serializable {

    @NotBlank
    private String key;
}
