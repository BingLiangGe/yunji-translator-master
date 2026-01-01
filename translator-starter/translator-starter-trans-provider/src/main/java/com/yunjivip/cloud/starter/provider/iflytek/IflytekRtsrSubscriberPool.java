package com.yunjivip.cloud.starter.provider.iflytek;

import com.yunjivip.cloud.starter.provider.basic.SubscriberPool;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberInitDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekRasrSubscriberInitDto;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 科大讯飞语音识别订阅者
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Component
@Setter
@Slf4j
public class IflytekRtsrSubscriberPool extends SubscriberPool<IflytekRtsrSubscriber> {

    @Override
    protected IflytekRtsrSubscriber init(SubscriberInitDto init) {
        return new IflytekRtsrSubscriber((IflytekRasrSubscriberInitDto) init);
    }
}
