package com.yunjivip.cloud.ws.gateway.components;

import cn.hutool.core.util.ObjectUtil;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.po.record.TtDictionaryDubboPO;
import com.yunjivip.cloud.dubbo.service.record.TtDictionaryDubboService;
import com.yunjivip.cloud.ws.gateway.components.factory.TtFactory;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.model.selector.TtChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Tt组件
 */
@Slf4j
@Component
public class TtComponent {
    @Autowired
    private TtFactory ttFactory;
    @Autowired
    private MessageConsumer messageConsumer;
    @DubboReference
    private TtDictionaryDubboService ttDictionaryDubboService;

    /**
     * @Author ethon
     * @Description TT文本翻译
     * 优先查找远程字典服务 如果未查找到对应的字典结果集 则调用第三方生成结果集，并保存为新的字典结果集
     * @Date 2023/10/9  5:29 PM
     **/
    public void translation(WsApiCodeEnum action, TtChannelSelectorVO vo, String sid, String text) {
        TtDictionaryDubboPO po = ttDictionaryDubboService.findById(vo.getFrom().getLangId(), vo.getTo().getLangId(), text);
        if (ObjectUtil.isNotEmpty(po)) {
            MessageInfo success = MessageInfo.success(sid, action, TranslationModeEnum.TT, po.getChannelCode(), 0, po.getResult());
            success.setNewDictionary(false);
            messageConsumer.consumer(success);
        } else {
            ttFactory.route(vo.getTranslator()).translation(action, sid, text, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode());
        }
    }

    /**
     * @Author ethon
     * @Description TT文本翻译 同步方法
     * @Date 2023/10/9  5:30 PM
     **/
    public MessageInfo syncTranslation(WsApiCodeEnum action, TtChannelSelectorVO vo, String sid, String text) {
        TtDictionaryDubboPO po = ttDictionaryDubboService.findById(vo.getFrom().getLangId(), vo.getTo().getLangId(), text);
        if (ObjectUtil.isNotEmpty(po)) {
            MessageInfo success = MessageInfo.success(sid, action, TranslationModeEnum.TT, po.getChannelCode(), 0, po.getResult());
            success.setNewDictionary(false);
            return success;
        }
        long time = System.currentTimeMillis();
        String resText = ttFactory.route(vo.getTranslator()).syncTranslation(action, sid, text, vo.getFrom().getLanguageCode(), vo.getTo().getLanguageCode());
        if (StringUtils.isBlank(resText)) {
            return MessageInfo.fail(sid, action, TranslationModeEnum.TT, vo.getTranslator().name(), "");
        }
        return MessageInfo.success(sid, action, TranslationModeEnum.TT, vo.getTranslator().name(), time, resText);
    }
}
