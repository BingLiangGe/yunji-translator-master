package com.yunjivip.cloud.api.outreach.async.tt;

import com.yunjivip.cloud.api.outreach.model.TtChannelSelectorVO;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;

/**
 * 文本翻译服务实现
 *
 * @author: X-TAN
 * @date: 2021-05-13 13:41
 */
public interface TtService {

    String translation(WsApiCodeEnum action, String sid, String text, TtChannelSelectorVO vo, ApiAuthEntity auth) throws Exception;
}
