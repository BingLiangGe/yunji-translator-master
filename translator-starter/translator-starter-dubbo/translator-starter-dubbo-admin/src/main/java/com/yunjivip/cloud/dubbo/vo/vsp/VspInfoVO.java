package com.yunjivip.cloud.dubbo.vo.vsp;

import lombok.Data;

import java.io.Serializable;

/**
 * 接入商传输对象实体
 * @author: X-TAN
 * @date: 2021-05-25 11:04
 */
@Data
public class VspInfoVO implements Serializable {

    /**
     * id
     */
    private Long id;

    /**
     * 业务id
     */
    private String vspBizId;

}
