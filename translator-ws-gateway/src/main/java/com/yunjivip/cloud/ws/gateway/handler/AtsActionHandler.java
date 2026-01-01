package com.yunjivip.cloud.ws.gateway.handler;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.Assert;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.AsrComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.AtsCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.AtsRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.AtsChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * ATS处理服务
 *
 * @author: X-TAN
 * @date: 2021-05-10 19:59
 */
@Slf4j
@Service
public class AtsActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private AtsCache atsCache;

    @Autowired
    private AsrComponent asrComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Override
    public void messageHandler(Session session, String message) {
        AtsRequest request = JSON.parseObject(message, AtsRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        checkParams(flag, request);
        if (FlagEnum.START.equals(flag)) {
            synchronized (request.getSeq()) {
                if (atsCache.hasSeq(request.getSeq())) {
                    log.error("ATS处理服务,请求重复提交:{},{}", request.getSeq(), message);
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                AtsChannelSelectorVO vo = channelSelectorService.atsChannelSelector(request.getFrom(), request.getTo(),
                        request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(),
                        request.getExtraParams(), request.getTtsFormat(), request.getSeq(), session);
                atsCache.put(sid, session, request, vo);
                log.info("ATS处理服务,asr服务START开始seq:{},sid:{},请求数据:{},ats选举:{}", request.getSeq(), sid, request.toJSONString(), JSONObject.toJSONString(vo));
                asrComponent.start(WsApiCodeEnum.ATS, request.getSid(), vo.getAsr());
                asrComponent.monirotAts(session.getTag(), request, vo);
            }
        }else if (FlagEnum.END.equals(flag)) {
            AtsRequest atsRequest = atsCache.getRequest(session.id().asLongText());
            if (null == atsRequest) {
                log.error("ATS处理服务,end缓存信息失效:{},{},{}",request.getSeq(),session.id().asLongText(),message);
                return;
            }
            AtsChannelSelectorVO vo = atsCache.getChannelSelectVO(atsRequest.getSid());
            log.info("ATS处理服务,asr服务END结束seq:{},sid:{},请求数据:{},ats选举:{}",atsRequest.getSeq(),atsRequest.getSid(), atsRequest.toJSONString(),JSONObject.toJSONString(vo));
            if (null != vo) {
                asrComponent.end(WsApiCodeEnum.ATS, atsRequest.getSid(), vo.getAsr());
            }
        }else{
            log.error("ATS处理服务,ATS请求服务提交类型错误:{},{}",request.getSeq(),message);
        }
    }

    /**
    * @Author yang
    * @Description 如果已经start初始化好了之后,字节流数组上送给第三方
    * @Date 2022/11/15  8:33 PM
    **/
    @Override
    public void binaryHandler(String sid, ByteBuf bytes) {
        AtsChannelSelectorVO atsChannelSelectorVO = atsCache.getChannelSelectVO(sid);
        if (ObjectUtil.isEmpty(atsChannelSelectorVO)) {
            log.error("ATS处理服务,doing缓存信息失效:{}", sid);
            return;
        }
        asrComponent.doing(sid, bytes, atsChannelSelectorVO.getAsr());
        atsCache.refresh(sid);
    }

    /**
    * @Author yang
    * @Description 参数校验
    * @Date 2022/11/15  8:35 PM
    **/
    private void checkParams(FlagEnum flag, AtsRequest request) {
        if (FlagEnum.START.equals(flag)) {
            AudioFormatEnum.getEnum(request.getAsrFormat());
            AudioFormatEnum.getEnum(request.getTtsFormat());
            Assert.check(request.getFrom() == null || request.getFrom() == 0, ResponseStatus.BAD_REQUEST, "参数错误：from，不能为空或者0");
            Assert.check(request.getTo() == null || request.getTo() == 0, ResponseStatus.BAD_REQUEST, "参数错误：to，不能为空或者0");
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }else if (FlagEnum.END.equals(flag)) {
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
    }
}
