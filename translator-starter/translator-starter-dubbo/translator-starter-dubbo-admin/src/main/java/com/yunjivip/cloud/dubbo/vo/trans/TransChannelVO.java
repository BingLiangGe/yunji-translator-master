package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 语音服务第三方实体
 *
 * @author: X-TAN
 * @date: 2021-05-07 19:16
 */
@Data
public class TransChannelVO implements Serializable {

    /**
     * 主键
     */
    private Integer channelId;

    /**
     * 通道名称
     */
    private String channelName;

    /**
     * 通道code
     */
    private String channelCode;

    /**
     * 通道tts请求返回的音频格式
     */
    private String ttsUrlAudioFormats;

    /**
     * 通道支持异步转写的音频格式
     */
    private String asrAudioFormats;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;


    /**
     * @Author face
     * @Description 状态 1：启用 2：禁用
     * @Date 2021/11/10
     **/
    private Integer status;
}
