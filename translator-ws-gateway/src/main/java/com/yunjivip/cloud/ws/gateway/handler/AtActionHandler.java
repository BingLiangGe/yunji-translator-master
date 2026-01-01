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
import com.yunjivip.cloud.ws.gateway.components.cache.AtCache;
import com.yunjivip.cloud.ws.gateway.components.cache.MonitorCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.AtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.AtChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


/**
 * AT处理服务
 * <p>
 * Created by mike on 2025/03/21
 *
 * @see ActionHandler
 */
@Slf4j
@Service
public class AtActionHandler implements ActionHandler {

    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Autowired
    private AtCache atCache;

    @Autowired
    private AsrComponent asrComponent;

    @Autowired
    private MonitorCache monitorCache;

    @Override
    public void messageHandler(Session session, String message) {
        AtRequest request = JSON.parseObject(message, AtRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        checkParams(flag, request);
        if (FlagEnum.START.equals(flag)) {
            synchronized (request.getSeq()) {
                if (atCache.hasSeq(request.getSeq())) {
                    log.error("AT处理服务,请求重复提交:{},{}", request.getSeq(), message);
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                AtChannelSelectorVO vo = channelSelectorService.atChannelSelector(request.getSeq(), request.getFrom(), request.getTo(),
                        request.getAuto(), request.getFlow(), request.getDetectMode(), request.getAsrFormat(), request.getExtraParams(), session);
                atCache.put(sid, session, request, vo);
                log.info("AT处理服务,asr服务START开始seq:{},sid:{},请求数据:{},at选举:{}", request.getSeq(), sid, request.toJSONString(), JSONObject.toJSONString(vo));
                asrComponent.start(WsApiCodeEnum.AT, request.getSid(), vo.getAsr());
                asrComponent.monirotAt(session.getTag(), request, vo);
            }
        } else if (FlagEnum.END.equals(flag)) {
            AtRequest atRequest = atCache.getRequest(session.id().asLongText());
            if (null == atRequest) {
                log.error("AT处理服务,end缓存信息失效:{},{},{}", request.getSeq(), session.id().asLongText(), message);
                return;
            }
            AtChannelSelectorVO vo = atCache.getChannelSelectVO(atRequest.getSid());
            log.info("AT处理服务,asr服务END结束seq:{},sid:{},请求数据:{},at选举:{}", atRequest.getSeq(), atRequest.getSid(), atRequest.toJSONString(), JSONObject.toJSONString(vo));
            if (null != vo) {
                asrComponent.end(WsApiCodeEnum.AT, atRequest.getSid(), vo.getAsr());
            }
        } else {
            log.error("AT处理服务,AT请求服务提交类型错误:{},{}", request.getSeq(), message);
        }
    }

    /**
     * @Author yang
     * @Description 如果已经start初始化好了之后, 字节流数组上送给第三方
     * @Date 2022/11/15  8:33 PM
     **/
    @Override
    public void binaryHandler(String sid, ByteBuf bytes) {
        AtChannelSelectorVO atChannelSelectorVO = atCache.getChannelSelectVO(sid);
        if (ObjectUtil.isEmpty(atChannelSelectorVO)) {
            log.error("AT处理服务,doing缓存信息失效:{}", sid);
            return;
        }
        asrComponent.doing(sid, bytes, atChannelSelectorVO.getAsr());
        atCache.refresh(sid);
    }

    /**
     * @Author yang
     * @Description 参数校验
     * @Date 2022/11/15  8:35 PM
     **/
    private void checkParams(FlagEnum flag, AtRequest request) {
        if (FlagEnum.START.equals(flag)) {
            AudioFormatEnum.getEnum(request.getAsrFormat());
            Assert.check(request.getFrom() == null || request.getFrom() == 0, ResponseStatus.BAD_REQUEST, "参数错误：from，不能为空或者0");
            Assert.check(request.getTo() == null || request.getTo() == 0, ResponseStatus.BAD_REQUEST, "参数错误：to，不能为空或者0");
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        } else if (FlagEnum.END.equals(flag)) {
            Assert.check(StringUtils.isBlank(request.getSeq()), ResponseStatus.BAD_REQUEST, "参数错误：seq，不能为空");
        }
    }
}
