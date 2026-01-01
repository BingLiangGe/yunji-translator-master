package com.yunjivip.cloud.starter.provider.iflytek;

import com.yunjivip.cloud.starter.provider.basic.SubscriberPool;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberInitDto;
import com.yunjivip.cloud.starter.provider.iflytek.dto.IflytekSubscriberInitDto;
import lombok.Setter;
import org.springframework.stereotype.Component;

import java.util.function.Consumer;

/**
 * 科大讯飞语音识别订阅者
 *
 * @author: X-TAN
 * @date: 2024-09-02
 */
@Component
@Setter
public class IflytekAsrSubscriberPool extends SubscriberPool<IflytekAsrSubscriber> {

    @Override
    protected IflytekAsrSubscriber init(SubscriberInitDto init) {
        return new IflytekAsrSubscriber((IflytekSubscriberInitDto) init);
    }



}
