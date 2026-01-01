package com.yunjivip.cloud.dubbo.vo.trans;

import com.yunjivip.cloud.core.enums.AsyncTransferTypeEnum;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/4/18
 */
@Data
public class AsyncTransVO implements Serializable {
    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 文件名
     */
    private String fileName;

    /**
     * 源文件地址
     */
    private String fileUrl;

    /**
     * 录音转写源文件后文件地址
     */
    private String sourceFileUrl;

    /**
     * 翻译后文件地址
     */
    private String transFileUrl;

    /**
     * 源语言id
     */
    private Integer fromId;

    /**
     * 目标语言id
     */
    private Integer toId;

    /**
     * 翻译类型 0：音频 1：文本
     * @see AsyncTransferTypeEnum
     */
    private Integer transType;

    /**
     * 状态-1-转写失败，0-转写中，1-转写完成
     */
    private Integer status;

    /**
     * 创建人
     */
    private String createUser;

    /**
     * 应用id
     */
    private String appId;
}
