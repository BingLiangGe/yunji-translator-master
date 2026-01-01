package com.yunjivip.cloud.ws.gateway.components;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.dubbo.vo.trans.TransMonitorRecordVO;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.cache.AsrCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.components.factory.AsrFactory;
import com.yunjivip.cloud.ws.gateway.model.request.AsrRequest;
import com.yunjivip.cloud.ws.gateway.model.request.AtRequest;
import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.AtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.AtsChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.utils.AudioCodecUtil;
import io.netty.buffer.ByteBuf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * asr组件
 */
@Component
public class AsrComponent {
    @Autowired
    private AsrCache asrCache;
    @Autowired
    private AsrFactory asrFactory;
    @Autowired
    private MonitorCache monitorCache;

    /**
     * @Author ethon
     * @Description 向第三方发送start报文
     * @Date 2023/10/9  5:32 PM
     **/
    public void start(WsApiCodeEnum action, String sid, AsrChannelSelectorVO vo) {
        asrFactory.route(vo.getTranslator()).startOrEnd(action, FlagEnum.START, sid, vo);
    }

    /**
     * @Author ethon
     * @Description 向第三方发送doing
     * @Date 2023/10/9  5:32 PM
     **/
    public void doing(String sid, ByteBuf byteBuf, AsrChannelSelectorVO vo) {
        AudioCodecUtil.decodeBytes(vo, byteBuf, bytes -> {
            asrFactory.route(vo.getTranslator()).doing(sid, bytes);
        });
    }

    /**
     * @Author ethon
     * @Description 向第三方发送end报文
     * @Date 2023/10/9  5:32 PM
     **/
    public void end(WsApiCodeEnum action, String sid, AsrChannelSelectorVO vo) {
        if (null != vo) {
            asrFactory.route(vo.getTranslator()).startOrEnd(action, FlagEnum.END, sid, vo);
        }
    }

    public void monirotAts(String tag, AtsRequest request, AtsChannelSelectorVO vo) {
        TransMonitorRecordVO recordVO = new TransMonitorRecordVO();
        recordVO.setTag(tag);
        recordVO.setAction(request.getAction());
        recordVO.setSeq(request.getSeq());
        recordVO.setFromId(request.getFrom());
        recordVO.setToId(request.getTo());
        JSONObject channels = new JSONObject();
        channels.put("ASR", vo.getAsr().getTranslator().name());
        channels.put("TT", vo.getTt().getTranslator().name());
        channels.put("TTS", vo.getTts().getTranslator().name());
        recordVO.setChannels(channels.toJSONString());
        recordVO.setStatus(0);
        monitorCache.put(request.getSeq(), recordVO);
    }

    public void monirotAt(String tag, AtRequest request, AtChannelSelectorVO vo) {
        TransMonitorRecordVO recordVO = new TransMonitorRecordVO();
        recordVO.setTag(tag);
        recordVO.setAction(request.getAction());
        recordVO.setSeq(request.getSeq());
        recordVO.setFromId(request.getFrom());
        recordVO.setToId(request.getTo());
        JSONObject channels = new JSONObject();
        channels.put("ASR", vo.getAsr().getTranslator().name());
        channels.put("TT", vo.getTt().getTranslator().name());
        recordVO.setChannels(channels.toJSONString());
        recordVO.setStatus(0);
        monitorCache.put(request.getSeq(), recordVO);
    }

    public void monirotAsr(String seq, Session session, AsrRequest request, AsrChannelSelectorVO vo) {
        TransMonitorRecordVO recordVO = new TransMonitorRecordVO();
        recordVO.setAction(seq.contains("TRANS_RECORD") ? "TRANS_RECORD" : request.getAction());
        recordVO.setSeq(seq);
        JSONObject channels = new JSONObject();
        channels.put("ASR", vo.getTranslator().name());
        recordVO.setChannels(channels.toJSONString());
        recordVO.setFromId(request.getFrom());
        recordVO.setTag(session.getTag());
        recordVO.setStatus(0);
        monitorCache.put(seq, recordVO);
    }

}
