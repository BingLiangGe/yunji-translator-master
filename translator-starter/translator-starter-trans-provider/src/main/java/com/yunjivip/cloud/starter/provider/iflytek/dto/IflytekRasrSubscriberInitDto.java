package com.yunjivip.cloud.starter.provider.iflytek.dto;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * 科大讯飞初始化对象
 *
 * @author: X-TAN
 * @date: 2024-09-04
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class IflytekRasrSubscriberInitDto extends IflytekSubscriberInitDto {

    @ApiModelProperty("语言id")
    private Integer langId;

    @ApiModelProperty("实时语音转写语种，不传默认为中文")
    private String languageCode;
    /**
     * 扩展语种id
     */
    private Integer targetLangId;

    /**
     * 远近场切换，不传此参数或传1代表远场，传2代表近场
     */
    private Integer vadMdn;

    @ApiModelProperty("语言识别模式，默认为模式1中英文模式")
    private Integer engLangType;

    @ApiModelProperty("目标翻译语种：控制把源语言转换成什么类型的语言；\n" +
            "请注意类似英文转成法语必须以中文为过渡语言，即英-中-法，暂不支持不含中文语种之间的直接转换；\n" +
            "中文：cn\n" +
            "英文：en\n" +
            "日语：ja\n" +
            "韩语：ko\n" +
            "俄语：ru\n" +
            "法语：fr\n" +
            "西班牙语：es\n" +
            "越南语：vi\n" +
            "广东话：cn_cantonese")
    private String targetLanguageCode;

    /**
     * 翻译模式
     */
    private TranslationModeEnum mode;


}
