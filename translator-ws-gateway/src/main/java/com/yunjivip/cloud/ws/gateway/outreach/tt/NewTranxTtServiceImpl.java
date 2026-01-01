package com.yunjivip.cloud.ws.gateway.outreach.tt;

import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.newtranx.utils.NewTransDocUtils;
import com.yunjivip.cloud.ws.gateway.consumer.MessageConsumer;
import com.yunjivip.cloud.ws.gateway.outreach.tt.base.TtService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO
 * @date 2022/6/8
 */
@Slf4j
@Service
public class NewTranxTtServiceImpl implements TtService {

    @Autowired
    private MessageConsumer messageConsumer;

    @Override
    public void translation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("新译 -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        String resText = null;
        try {
            String common = fromCode.concat("-").concat(toCode);
            List<String> result = NewTransDocUtils.ttBatch(common, new String[]{text});
            resText = result.stream().collect(Collectors.joining());
        } catch(Exception e) {
            log.error("新译 -> [TT] -> 异常：", e);
        }
        if (resText == null) {
            messageConsumer.consumer(MessageInfo.fail(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.NEWTRANX.name(), ResponseStatus.TT_NOT_FOUND.reasonZh()));
        } else {
            messageConsumer.consumer(MessageInfo.success(sid, action, TranslationModeEnum.TT, TranslatorNameEnum.NEWTRANX.name(), time, resText));
        }
    }

    @Override
    public String syncTranslation(WsApiCodeEnum action, String sid, String text, String fromCode, String toCode) {
        log.info("新译SYNC -> [TT] -> action:{}, sid:{}, fromCode:{}, toCode:{}, text:{}", action, sid, fromCode, toCode, text);
        long time = System.currentTimeMillis();
        String resText = null;
        try {
            String common = fromCode.concat("-").concat(toCode);
            List<String> result = NewTransDocUtils.ttBatch(common, new String[]{text});
            resText = result.stream().collect(Collectors.joining());
        } catch(Exception e) {
            log.error("新译SYNC -> [TT] -> action:{}, sid:{}, 异常:{}", action, sid, e);
        }
        long endTime = System.currentTimeMillis();
        log.info("新译SYNC -> [TT] -> 耗时：{} ms", (endTime - time));
        return resText;
    }
}
