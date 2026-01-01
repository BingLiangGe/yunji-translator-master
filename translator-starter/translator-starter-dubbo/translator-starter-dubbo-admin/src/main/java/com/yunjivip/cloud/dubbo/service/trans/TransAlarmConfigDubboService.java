package com.yunjivip.cloud.dubbo.service.trans;

import com.yunjivip.cloud.dubbo.vo.trans.TransAlarmConfigVO;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/29
 */
public interface TransAlarmConfigDubboService {

    /**
     * 根据通道、翻译模型查询该通道翻译模型的告警配置
     * @param channelCode
     * @param mode
     * @return
     */
    TransAlarmConfigVO selectAlarmConfigByChannelAndMode(String channelCode,String mode);

    /**
     * 增加告警次数
     * @param id
     */
    void alarmIncrease(Long id);
}
