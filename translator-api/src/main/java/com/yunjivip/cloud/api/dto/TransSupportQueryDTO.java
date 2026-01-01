package com.yunjivip.cloud.api.dto;

import lombok.Data;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/15
 */
@Data
public class TransSupportQueryDTO {

    private String channel;

    private String model;

    private Integer fromLangId;

}
