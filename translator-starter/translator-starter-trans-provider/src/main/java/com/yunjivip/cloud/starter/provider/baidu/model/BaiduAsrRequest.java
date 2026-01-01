package com.yunjivip.cloud.starter.provider.baidu.model;

import lombok.Data;

/**
 * @author cyr
 * @date 2021/7/21
 */
@Data
public class BaiduAsrRequest {
    /**
     * 语音文件的格式，pcm/wav/amr/m4a。不区分大小写。推荐pcm文件
     */
    private String format;
    /**
     * 采样率，16000、8000，固定值
     */
    private Integer rate;
    /**
     * 声道数，仅支持单声道，请填写固定值 1
     */
    private Integer channel;
    /**
     * 用户唯一标识，用来区分用户，计算UV值。建议填写能区分用户的机器 MAC 地址或 IMEI 码，长度为60字符以内
     */
    private String cuid;
    /**
     * 开放平台获取到的开发者[access_token]获取 Access Token "access_token")
     */
    private String token;
    /**
     * 本地语音文件的二进制语音数据 ，需要进行base64 编码。与len参数连一起使用。
     */
    private String speech;
    /**
     * 本地语音文件的的字节数，单位字节
     */
    private Integer len;

    /**
     * 不填写 lan 参数生效，都不填写，默认 1537（普通话 输入法模型），dev_pid 参数见本节开头的表格
     */
    private String devPid;

}