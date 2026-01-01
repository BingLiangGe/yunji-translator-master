package com.yunjivip.cloud.api.record;

import com.yunjivip.cloud.api.factory.TtFactory;
import com.yunjivip.cloud.api.lang.ChannelSelectorService;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.outreach.model.TtRequest;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Tt组件
 *
 * @author: X-TAN
 * @date: 2021-05-20 16:37
 */
@Slf4j
@Component
public class TtComponent {


    @Autowired
    private TtFactory ttFactory;

    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    @Autowired
    private MessageConsumer messageConsumer;

    @Autowired
    private ChannelSelectorService channelSelectorService;

    /**
     * tt 文本翻译
     * 优先查找远程字典服务
     * 如果未查找到对应的字典结果集
     * 则调用第三方生成结果集，并保存为新的字典结果集
     */
//    public String translation(WsApiCodeEnum action, TtRequest request, String sid, String text, ApiAuthEntity auth) throws Exception {
//        TtChannelSelectorVO vo = channelSelectorService.ttChannelSelector(request.getFrom(), request.getTo());
//        log.info("异步转写 -> [TT] -> 选举通道：{}",vo.getTranslator().name());
//        // 先调用远程字典服务，如果字典中已经存在了该结果，直接返回
//        TtDictionaryDubboPO po = ttDictionaryDubboService.findById(vo.getFrom().getLangId(), vo.getTo().getLangId(), text);
//        if (null != po) {
//            log.info("异步转写 -> [TT] -> 字典中存在任务目标");
//            MessageInfo success = MessageInfo.success(sid, action, TranslationModeEnum.TT, vo.getTranslator().name(), 0, po.getContent(), auth, vo.getFrom().getLangId(), vo.getTo().getLangId(), po.getResult());
//            //告诉消费者，在保存记录的时候，这个并非是一个新的字典值
//            success.setNewDictionary(false);
//            //通知消费者消费该信息
//            messageConsumer.consumer(success);
//            return po.getResult();
//        } else {
//            log.info("异步转写 -> [TT] -> 开始调用第三方：{}",vo.getTranslator().name());
//            return ttFactory.route(vo.getTranslator()).translation(action, sid, text, vo, auth);
//        }
//    }
    public String translation(WsApiCodeEnum action, TtRequest request, String sid, String text, ApiAuthEntity auth) throws Exception {
        TtChannelSelectorVO vo = channelSelectorService.ttChannelSelector(request.getFrom(), request.getTo());
        log.info("异步转写 -> [TT] -> 选举通道：{}",vo.getTranslator().name());
        return ttFactory.route(TranslatorNameEnum.MICROSOFT).translation(action, sid, text, vo, auth);
    }
}
