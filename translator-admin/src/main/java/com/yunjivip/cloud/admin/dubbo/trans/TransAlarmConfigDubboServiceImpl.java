package com.yunjivip.cloud.admin.dubbo.trans;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.yunjivip.cloud.admin.model.trans.TransAlarmConfig;
import com.yunjivip.cloud.admin.service.trans.TransAlarmConfigService;
import com.yunjivip.cloud.dubbo.service.trans.TransAlarmConfigDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransAlarmConfigVO;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author snh
 * @description: TODO
 * @date 2021/12/29
 */
@DubboService
public class TransAlarmConfigDubboServiceImpl implements TransAlarmConfigDubboService {

    @Autowired
    private TransAlarmConfigService transAlarmConfigService;

    @Override
    public TransAlarmConfigVO selectAlarmConfigByChannelAndMode(String channelCode, String mode) {
        if(StringUtils.isBlank(channelCode) || StringUtils.isBlank(mode)){
            return null;
        }
        TransAlarmConfig alarmConfig = transAlarmConfigService.getOne(Wrappers.<TransAlarmConfig>lambdaQuery()
                .eq(TransAlarmConfig::getChannelCode, channelCode)
                .eq(TransAlarmConfig::getMode, mode)
                .eq(TransAlarmConfig::isEnabled, 1)
        );
        if(alarmConfig==null){
            return null;
        }
        TransAlarmConfigVO vo=new TransAlarmConfigVO();
        BeanUtils.copyProperties(alarmConfig,vo);
        return vo;
    }

    @Override
    public void alarmIncrease(Long id) {
        transAlarmConfigService.update(Wrappers.<TransAlarmConfig>lambdaUpdate()
                .setSql("alarm_count=alarm_count+1")
                .eq(TransAlarmConfig::getId,id)
        );
    }
}
