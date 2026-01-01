package com.yunjivip.cloud.dubbo.po.user;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author snh
 * @description: TODO
 * @date 2021/10/8
 */
@Builder
@Data
public class CloudUserAccountPO implements Serializable {

    /**
     * 账户ID
     */
    private Long accountId;
    /**
     * 账户可用余额
     */
    private BigDecimal balance;

    /**
     * 冻结余额
     */
    private BigDecimal freezeBalance;

    /**
     * 账户等级
     */
    private Integer level;

    /**
     * 账户类型
     */
    private Integer accountType;
}
