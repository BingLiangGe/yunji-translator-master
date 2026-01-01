package com.yunjivip.cloud.auth.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author John
 * @since 2021/11/25 9:37
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class OfflineAuthDTO implements Serializable {

    @NotBlank
    private String sign;

    @NotBlank
    private String timestamp;

    @NotBlank
    private String appId;

    @NotBlank
    private String tag;
}
