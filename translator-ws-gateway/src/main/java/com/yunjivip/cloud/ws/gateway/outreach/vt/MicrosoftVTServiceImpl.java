package com.yunjivip.cloud.ws.gateway.outreach.vt;

import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.starter.provider.basic.FrameAccumulator;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftVTLDServer;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.model.request.VTRequest;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.vt.base.ActionEnum;
import com.yunjivip.cloud.ws.gateway.outreach.vt.base.VTService;
import com.yunjivip.cloud.ws.gateway.outreach.vt.base.vtLdServiceCache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MicrosoftVTServiceImpl implements VTService {
    private final VTCache vtCache;
    private final vtLdServiceCache vtldServiceCache;
    private final FrameAccumulator frameAccumulator; // 数据攒帧器
    @Autowired
    private MicrosoftConfig microsoftConfig;
    /**
     * @Author yang
     * @Description 微软语音翻译服务
     * @Date 2022/12/25  3:29 PM
     **/
    @Override
    public void startOrEnd(WsApiCodeEnum action, FlagEnum flag, String seq, VtChannelSelectorVO vo) {
        VTRequest vtRequest = vtCache.getRequestBySeq(seq);
        MicrosoftConfig.Vt vt = microsoftConfig.getVt();
        if (FlagEnum.START.equals(flag)) {
            log.info("微软VT-请求开始Start,sid:{},action:{},flag:{},vtRequest:{}", seq, action, flag, vtRequest);
            MicrosoftVTLDServer serviceManger = vtldServiceCache.serviceManger(vtRequest.getSeq(), ActionEnum.INIT);
            if (vt.isFrameEnabled()) {
                // 添加攒帧配置
                frameAccumulator.addConfig(vtRequest.getSeq(), FrameAccumulator.Config.create()
                        .frameSize(vt.getFrameSize()).build(), serviceManger::doing);
            }
        } else if (FlagEnum.END.equals(flag)) {
            log.info("微软VT-请求结束end,sid:{},action:{},flag:{},vtRequest:{}", seq, action, flag, vtRequest);
            frameAccumulator.remove(vtRequest.getSeq());
            vtldServiceCache.serviceManger(vtRequest.getSeq(), ActionEnum.CLOST);
            // 销毁VT缓存
//            vtldServiceCache.close(vtRequest.getSeq());
        }
    }

    @Override
    public void doing(String seq, byte[] audio) {
        try {
            if (microsoftConfig.getVt().isFrameEnabled()) {
                frameAccumulator.addFrame(seq, audio);
            } else {
                MicrosoftVTLDServer servicedManger = vtldServiceCache.serviceManger(seq, ActionEnum.DOINT);
                if (servicedManger != null) {
                    servicedManger.doing(audio);
                }
            }
        } catch (Exception e) {
            log.error("微软VT-doing异常:{}", seq, e);
        }
    }


}
