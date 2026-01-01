package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.TsCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.TsRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.TsChannelSelectorVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Ts处理器 tt + tts
 * <p>
 * Created by mike on 2025/05/14
 *
 * @see ActionHandler
 */
@Slf4j
@Service
public class TsActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;
    @Autowired
    private TtComponent ttComponent;
    @Autowired
    private TsCache tsCache;

    @Override
    public void messageHandler(Session session, String message) {
        TsRequest request = JSON.parseObject(message, TsRequest.class);
        checkParams(request);
        String seq = request.getSeq();
        if (tsCache.hasSeq(request.getSeq())) {
            throw new BusinessException(ResponseStatus.LOCKED);
        }
        String sid = SnowFlake.nextStrId();

        TsChannelSelectorVO vo = channelSelectorService.tsChannelSelector(request.getFrom(), request.getTo(), request.getTtsFormat(), seq, session);
        log.info("ts处理服务messageHandler，选择第三方服务通道,sessionId:{},sid:{},seq:{},data:{}", session.id().asLongText(), sid, seq, JSON.toJSONString(vo));
        tsCache.put(sid, session, request, vo);

        //调用第三方
        ttComponent.translation(WsApiCodeEnum.TS, vo.getTt(), request.getSid(), request.getText());
        // 移除缓存
        tsCache.remove(sid);
    }

    @Override
    public void binaryHandler(String sid, byte[] bytes) {

    }

    private void checkParams(TsRequest request) {
        Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "seq不能为空");
        Assert.check(StringUtils.isBlank(request.getText()), ResponseStatus.BAD_REQUEST, "text不能为空");
        Assert.check(request.getFrom() == null || 0 == request.getFrom(), ResponseStatus.BAD_REQUEST, "from不能为空或者0");
        Assert.check(request.getTo() == null || 0 == request.getTo(), ResponseStatus.BAD_REQUEST, "to不能为空或者0");
        AudioFormatEnum.getEnum(request.getTtsFormat());
        if (tsCache.hasSeq(request.getSeq())) {
            throw new BusinessException(ResponseStatus.LOCKED);
        }
    }
}
