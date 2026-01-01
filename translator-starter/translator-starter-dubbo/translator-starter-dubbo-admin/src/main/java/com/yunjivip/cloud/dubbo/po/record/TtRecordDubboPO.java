package com.yunjivip.cloud.dubbo.po.record;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * TT记录
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
public class TtRecordDubboPO implements Serializable {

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
     * 目标语言id
     */
    private Integer to;

    /**
     * 源文本内容
     */
    private String content;

    /**
     * 翻译后的结果
     */
    private String result;

    /**
     * 使用通道的标识
     */
    private String channelCode;

    /**
     * 翻译是否成功
     */
    private Boolean status;

    /**
     * 任务状态：-1 失败，0 初始化，1成功
     */
    private Integer taskState=0;

    /**
     * 是否为批量翻译
     */
    private boolean batch;

    /**
     * 使用者唯一标识
     */
    private String tag;

    /**
     * 翻译用到的时间
     */
    private Long time;

    private LocalDateTime createTime;

    public static TtRecordDubboPO builder(
            Long time, String action, Integer from, Integer to, String channelCode, String sid, String seq, String content, String result, String ip, String appBizId, String tag
    ) {
        TtRecordDubboPO record = new TtRecordDubboPO();
        record.setTime(time);
        record.setAction(action);
        record.setFrom(from);
        record.setChannelCode(channelCode);
        record.setId(sid);
        record.setSeq(seq);
        record.setTo(to);
        record.setContent(content);
        record.setResult(result);
        record.setStatus(StringUtils.isNotBlank(result));
        record.setIp(ip);
        record.setAppBizId(appBizId);
        record.setTag(tag);
        return record;
    }

}
