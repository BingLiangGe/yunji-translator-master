package com.yunjivip.cloud.api.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 录音转写查询dto
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Data
public class AsyncTransferQueryDTO implements Serializable {

    private String orderNo;
    private String[] orderNos; // 批量查询
}
