package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.MessageInfo;
import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.api.record.MessageConsumer;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.provider.newtranx.NewTranxServer;
import com.yunjivip.cloud.starter.provider.newtranx.utils.NewTransDocUtils;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author snh
 * @description: TODO
 * @date 2022/2/10
 */
@Service
public class NewTranxTtServiceImpl implements TtService{

    @Autowired
    private NewTranxServer newTranxServer;

    @Autowired
    private MessageConsumer messageConsumer;

    @Override
    public String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) throws SocketTimeoutException {
        long time=System.currentTimeMillis();
        String from=String.format("%s-%s",vo.getFrom().getLanguageCode(),vo.getTo().getLanguageCode());
//        ProviderTtResponse response = newTranxServer.tt(from, text);
        List<String> result = NewTransDocUtils.ttBatch(from, new String[]{text});
        ProviderTtResponse response;
        if(!CollectionUtils.isEmpty(result)){
            response = ProviderTtResponse.success(result.stream().collect(Collectors.joining()));
        }else{
            response = ProviderTtResponse.fail(ResponseStatus.TT_NOT_FOUND.reasonZh());
        }
        if(response.isSuccess()){
            messageConsumer.consumer(
                    MessageInfo.success(sid,action, TranslationModeEnum.TT,vo.getTranslator().name(),time,text,auth,vo.getFrom().getLangId(),vo.getTo().getLangId(),response.getText())
            );
            return response.getText();
        }else{
            messageConsumer.consumer(
                    MessageInfo.fail(sid,action,TranslationModeEnum.TT,vo.getTranslator().name(), ResponseStatus.TT_NOT_FOUND.reasonZh(),auth)
            );
        }
        return null;
    }
}
