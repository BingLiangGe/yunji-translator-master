package com.yunjivip.cloud.ws.gateway.handler;

import cn.hutool.core.util.ArrayUtil;
import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.websocket.pojo.Session;
import com.yunjivip.cloud.ws.gateway.components.CtComponent;
import com.yunjivip.cloud.ws.gateway.components.cache.CtCache;
import com.yunjivip.cloud.ws.gateway.lang.ChannelSelectorService;
import com.yunjivip.cloud.ws.gateway.model.request.CtRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.CtChannelSelectorVO;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * CT对话翻译处理服务
 * <p>
 * Created by mike on 2025/04/25
 */
@Slf4j
@Service
public class CtActionHandler implements ActionHandler {
    @Autowired
    private CtCache ctCache;
    @Autowired
    private CtComponent ctComponent;
    @Autowired
    private ChannelSelectorService channelSelectorService;

    @Override
    public void messageHandler(Session session, String message) {
        CtRequest request = JSON.parseObject(message, CtRequest.class);
        FlagEnum flag = FlagEnum.getFlag(request.getFlag());
        checkParams(flag, request); // 参数校验

        if (flag == FlagEnum.START) {
            CtChannelSelectorVO vo;
            //DCL 防止重复请求
            if (ctCache.hasSeq(request.getSeq())) {
                throw new BusinessException(ResponseStatus.LOCKED);
            }
            synchronized (request.getSeq()) {
                if (ctCache.hasSeq(request.getSeq())) {
                    throw new BusinessException(ResponseStatus.LOCKED);
                }
                String sid = SnowFlake.nextStrId();
                request.setSid(sid);
                log.info("[CT -> START] -> sid:{}, seq:{} -> 请求数据：{}", sid, request.getSeq(), request.toJSONString());
                Integer from;
                if (request.getApiCode() == CtRequest.ApiCode.create) {
                    from = request.getApiRequest().cast(CtRequest.Create.class).getLangId();
                } else {
                    from = request.getApiRequest().cast(CtRequest.Join.class).getLangId();
                }
                // 第三方选举
                vo = channelSelectorService.ctChannelSelector(from, request.getAsrFormat(), request.getExtraParams(), request.getSeq(), session);
                // 保存通道选择结果
                ctCache.put(sid, session, request, vo);
            }
            // 向第三方发送start报文
            ctComponent.start(WsApiCodeEnum.SATS, request, vo);
        }
        // 发送DOING请求
        if (FlagEnum.DOING.equals(flag)) {
            CtRequest ctRequest = ctCache.getRequest(session.id().asLongText());
            if (ctRequest == null) {
                return;
            }
            request.setSid(ctRequest.getSid());
            ctRequest.setFlag(request.getFlag());
            log.info("[CT -> DOING] -> sid:{}, seq:{} -> 请求数据：{}", ctRequest.getSid(), request.getSeq(), request.toJSONString());
            // doing阶段， 处理apiCode请求
            CtChannelSelectorVO vo = ctCache.getChannelSelectVO(request.getSid());
            // 向第三方发送end报文
            if (vo != null) {
                ctComponent.doing(WsApiCodeEnum.CT, request);
            }
        }
        // 发送结束请求
        if (FlagEnum.END.equals(flag)) {
            CtRequest ctRequest = ctCache.getRequest(session.id().asLongText());
            if (ctRequest == null) {
                return;
            }
            request.setSid(ctRequest.getSid());
            ctRequest.setFlag(request.getFlag());
            log.info("[CT -> END] -> sid:{}, seq:{} -> 请求数据：{}", ctRequest.getSid(), request.getSeq(), request.toJSONString());
            CtChannelSelectorVO vo = ctCache.getChannelSelectVO(request.getSid());
            // 向第三方发送end报文
            if (vo != null) {
                ctComponent.end(WsApiCodeEnum.CT, request, vo);
            }
        }
    }

    @Override
    public void binaryHandler(String sid, ByteBuf byteBuf) {
        ctComponent.doing(sid, byteBuf);
        ctCache.refresh(sid);
    }

    /**
     * 参数校验
     *
     * @param flag    步骤
     * @param request 请求参数
     */
    private void checkParams(FlagEnum flag, CtRequest request) {
        request.validate();
        if (flag == FlagEnum.START) {
            CtRequest.ApiCode[] supportApiCodes = {CtRequest.ApiCode.create, CtRequest.ApiCode.join};
            if (!ArrayUtil.contains(supportApiCodes, request.getApiCode())) {
                throw new BusinessException(ResponseStatus.BAD_REQUEST, "START 动作不支持 apiCode: " + request.getApiCode());
            }
        } else if (flag == FlagEnum.DOING) {
            CtRequest.ApiCode[] supportApiCodes = {CtRequest.ApiCode.leave, CtRequest.ApiCode.lock, CtRequest.ApiCode.unlock,
                    CtRequest.ApiCode.addUser, CtRequest.ApiCode.removeUser, CtRequest.ApiCode.muteUser, CtRequest.ApiCode.unmuteUser,
                    CtRequest.ApiCode.muteAllUser, CtRequest.ApiCode.unmuteAllUser, CtRequest.ApiCode.message};
            if (!ArrayUtil.contains(supportApiCodes, request.getApiCode())) {
                throw new BusinessException(ResponseStatus.BAD_REQUEST, "DOING 动作不支持 apiCode: " + request.getApiCode());
            }
        } else if (flag == FlagEnum.END) {
            if (request.getApiCode() != CtRequest.ApiCode.end) {
                throw new BusinessException(ResponseStatus.BAD_REQUEST, "END 动作不支持 apiCode: " + request.getApiCode());
            }
        }
    }
}
