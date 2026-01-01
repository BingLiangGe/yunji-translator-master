package com.yunjivip.cloud.api.message.model;

import lombok.*;

import java.io.Serializable;

/**
 * 翻译项目核心功能使用产生的扣费消息
 *
 * @author: X-TAN
 * @date: 2024-01-01
 */
@Data
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TranslatorUsageCollectionMessage implements Serializable {

    /**
     * 请求唯一序列号
     */
    private String sid;

    /**
     * 翻译渠道
     */
    private String channel;

    /**
     * 源语言
     */
    private Integer from;

    /**
     * 目标语言
     */
    private Integer to;

    /**
     * appId
     */
    private String appId;

    /**
     * 设备号
     */
    private String deviceTag;

    /**
     * 业务类型 SATS ATS TTS TT ASR MEETING-会议，SIMULTANEOUS_INTERPRETATION-同声传译
     */
    private String businessType;


    /**
     * 扣费类型
     */
    private TranslatorFeeDeductionType type;

    /**
     * 如果 type 类型是 ASR ATS 的情况下，该值代表的是秒
     * 如果类型是 TT TTS 的情况下 该值为字数
     */
    private Long value;

    /**
     * VT业务类型
     *
     * @author: X-TAN
     * @date: 2024-01-01
     */
    public enum BusinessType {
        /**
         * 会议
         */
        MEETING,
        /**
         * 同声传译
         */
        SIMULTANEOUS_INTERPRETATION,
        /**
         * OCR识别
         */
        OCR,
        /**
         * 拍照翻译
         */
        PHOTO_BATCH,
        /**
         * 批量翻译
         */
        BATCH,
    }

    /**
     * 扣费支持类型
     *
     * @author: X-TAN
     * @date: 2024-01-01
     */
    public enum TranslatorFeeDeductionType {
        /**
         * 文本转文本
         */
        TT,
        /**
         * 文本转语音
         */
        TTS,
        /**
         * 语音识别
         */
        ASR,
        /**
         * 实时语音翻译
         */
        VT,
        /**
         * OCR
         */
        OCR,
        /**
         * 批量翻译
         */
        BATCH,
    }

}
