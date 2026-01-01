package com.yunjivip.cloud.dubbo.po.record;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * asr识别记录远程服务接口传输实体
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:46
 */
@Data
public class AsrRecordDubboPO implements Serializable {

    /**
     * 唯一序列号
     */
    private String id;

    /**
     * 客户端传入的唯一标识
     */
    private String seq;

    /**
     * 业务标识
     * {@link WsApiCodeEnum}
     */
    private String action;

    /**
     * app业务id
     */
    private String appBizId;

    /**
     * ip
     */
    private String ip;

    /**
     * 源语言id
     */
    private Integer from;

    /**
     * 识别的结果
     */
    private String result;

    /**
     * 使用通道的标识
     */
    private String channelCode;

    /**
     * 识别是否成功
     */
    private Boolean status;

    /**
     * 三方耗时时间 （毫秒）
     */
    private Long time;

    /**
     * 使用者唯一标识
     */
    private String tag;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 构建asr拾音记录
     *
     * @param time        三方耗时时间 （毫秒）
     * @param action      业务标识 {@link WsApiCodeEnum}
     * @param from        源语言id
     * @param channelCode 使用通道的标识
     * @param sid         记录id
     * @param seq         客户端请求标记
     * @param result      拾音结果
     * @param ip          客户端ip
     * @param appBizId    客户端appId
     * @return
     */
    public static AsrRecordDubboPO builder(
            Long time, String action, Integer from, String channelCode, String sid, String seq, String result, String ip, String appBizId, String tag
    ) {
        AsrRecordDubboPO record = new AsrRecordDubboPO();
        record.setTime(time);
        record.setAction(action);
        record.setFrom(from);
        record.setChannelCode(channelCode);
        record.setId(sid);
        record.setSeq(seq);
        record.setResult(result);
        record.setStatus(StringUtils.isNotBlank(result));
        record.setIp(ip);
        record.setAppBizId(appBizId);
        record.setTag(tag);
        return record;
    }

}
