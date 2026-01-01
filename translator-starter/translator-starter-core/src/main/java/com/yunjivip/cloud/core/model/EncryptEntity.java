package com.yunjivip.cloud.core.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EncryptEntity {

    private String key;

    private String iv;

}
