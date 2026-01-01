package com.yunjivip.cloud.ws.gateway.components.factory;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.InnerException;
import com.yunjivip.cloud.ws.gateway.handler.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * wsAction路由工厂
 * @author: X-TAN
 * @date: 2021-05-10 20:05
 */
@Service
public class WsHandlerFactory {

    @Autowired
    private AsrActionHandler asrActionHandler;
    @Autowired
    private TtActionHandler ttActionHandler;
    @Autowired
    private TtsActionHandler ttsActionHandler;
    @Autowired
    private AtActionHandler atActionHandler;
    @Autowired
    private AtsActionHandler atsActionHandler;
    @Autowired
    private SatsActionHandler satsActionHandler;
    @Autowired
    private MatsActionHandler matsActionHandler;
    @Autowired
    private LdActionHandler ldActionHandler;
    @Autowired
    private VTActionHandler vtActionHandler;
    @Autowired
    private CtActionHandler ctActionHandler;
    @Autowired
    private CtrlActionHandler ctrlActionHandler;
    @Autowired
    private TsActionHandler tsActionHandler;

    /**
     * 根据action路由具体的处理服务
     */
    public ActionHandler route(WsApiCodeEnum action) {
        switch (action) {
            case ASR:
                return asrActionHandler;
            case TT:
                return ttActionHandler;
            case TTS:
                return ttsActionHandler;
            case AT:
                return atActionHandler;
            case ATS:
                return atsActionHandler;
            case SATS:
                return satsActionHandler;
            case MATS:
                return matsActionHandler;
            case LD:
                return ldActionHandler;
            case VT:
                return vtActionHandler;
            case CT:
                return ctActionHandler;
            case CTRL:
                return ctrlActionHandler;
            case TS:
                return tsActionHandler;
            default:
                throw new InnerException("暂不支持该请求，action:" + action);
        }
    }
}
