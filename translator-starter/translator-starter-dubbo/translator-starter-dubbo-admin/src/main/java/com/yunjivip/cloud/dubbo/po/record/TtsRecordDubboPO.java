package com.yunjivip.cloud.dubbo.po.record;

import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * TTS记录
 *
 * @author: X-TAN
 * @date: 2021-05-25 16:30
 */
@Data
public class TtsRecordDubboPO implements Serializable {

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
     * 目标语言id
     */
    private Integer to;

    /**
     * 源文本内容
     */
    private String content;

    /**
     * 音频合成的地址
     */
    private String url;

    /**
     * 使用通道的标识
     */
    private String channelCode;

    /**
     * 翻译是否成功
     */
    private Boolean status;

    /**
     * 翻译用到的时间
     */
    private Long time;

    /**
     * 添加使用者唯一标识
     */
    private String tag;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 构建TTS合成记录
     *
     * @param time        请求第三方合成耗时
     * @param action      请求标识
     * @param channelCode 第三方标识
     * @param sid         记录唯一id
     * @param seq         客户端唯一id
     * @param to          目标语言id
     * @param content     需要合成语音的文本
     * @param url         合成语音的访问地址
     * @param ip          客户端ip地址
     * @param appBizId    业务appid
     * @return
     */
    public static TtsRecordDubboPO builder(Long time, String action, String channelCode, String sid, String seq, Integer to, String content, String url, String ip, String appBizId, String tag) {
        TtsRecordDubboPO record = new TtsRecordDubboPO();
        record.setTime(time);
        record.setAction(action);
        record.setChannelCode(channelCode);
        record.setId(sid);
        record.setSeq(seq);
        record.setTo(to);
        record.setContent(content);
        record.setStatus(StringUtils.isNotBlank(url));
        record.setUrl(url);
        record.setIp(ip);
        record.setAppBizId(appBizId);
        record.setTag(tag);
        return record;
    }

}
