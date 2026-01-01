package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/29
 */
@Data
public class TransAlarmConfigVO implements Serializable {

    private Long id;

    private String channelCode;

    private String mode;

    private Integer alarmCount;

    private Integer triggerTiming;

    private Integer failCount;

    private boolean enabled;

}
