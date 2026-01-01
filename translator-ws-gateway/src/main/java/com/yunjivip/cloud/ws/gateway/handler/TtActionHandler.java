package com.yunjivip.cloud.ws.gateway.handler;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.TtComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.cache.TtCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.TtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.TtChannelSelectorVO;
import io.netty.channel.ChannelId;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Tt消息处理类
 *
 * @author: X-TAN
 * @date: 2021-05-14 09:26
 */
@Slf4j
@Service
public class TtActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private TtCache ttCache;

    @Autowired
    private TtComponent ttComponent;

    @Autowired
    private MonitorCache monitorCache;

    /**
     * @Author face
     * @Description tt文本翻译处理服务
     * @Date 2021/11/9
     **/
    @Override
    public void messageHandler(Session session, String message) {
        TtRequest request = JSON.parseObject(message, TtRequest.class);
        String sid = SnowFlake.nextStrId();
        String seq = request.getSeq();
        if (ttCache.hasSeq(request.getSeq())) {
            throw new BusinessException(ResponseStatus.LOCKED);
        }
        ChannelId channelId = session.id();
        String sessionId = channelId.asLongText();

        checkParams(request);

        TtChannelSelectorVO vo = channelSelectorService.ttChannelSelector(seq, request.getFrom(), request.getTo(), session);
        log.info("tt文本翻译处理服务messageHandler，选择第三方服务通道,sessionId:{},sid:{},seq:{},data:{}", sessionId, sid, seq, JSON.toJSONString(vo));

        //缓存服务通道的信息，初始化返回信息
        ttCache.put(sid, session, request);
        TransMonitorRecordVO record = new TransMonitorRecordVO();
        record.setTag(session.getTag());
        record.setSeq(request.getSeq());
        record.setAction(request.getAction());
        record.setFromId(request.getFrom());
        record.setToId(record.getToId());
        record.setStatus(0);
        JSONObject channels = new JSONObject();
        channels.put("TT", vo.getTranslator().name());
        record.setChannels(channels.toJSONString());
        monitorCache.put(request.getSeq(), record);
        //调用第三方
        ttComponent.translation(WsApiCodeEnum.TT, vo, request.getSid(), request.getText());
    }

    @Override
    public void binaryHandler(String sessionId, byte[] bytes) {
    }

    /**
     * 参数校验
     *
     * @param request
     */
    private void checkParams(TtRequest request) {
        Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "seq不能为空");
        Assert.check(StringUtils.isBlank(request.getText()), ResponseStatus.BAD_REQUEST, "text不能为空");
        Assert.check(request.getFrom() == null || 0 == request.getFrom(), ResponseStatus.BAD_REQUEST, "from不能为空或者0");
        Assert.check(request.getTo() == null || 0 == request.getTo(), ResponseStatus.BAD_REQUEST, "to不能为空或者0");
    }
}
