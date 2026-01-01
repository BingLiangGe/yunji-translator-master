package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Meeting
 *
 * @author wangweibin
 * @date 2018/7/27
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@XmlRootElement
@ApiModel(value = "MettingVo", description = "会议")
public class MeetingCreateVo extends IdEntity {

    @ApiModelProperty(value = "会议名称", required = true)
    private String name;

    @ApiModelProperty(value = "会议中所使用到的语种", required = true)
    private String[] languages;

    @ApiModelProperty(value = "转写服务名称[microsoft=微软]")
    private String transliteration;

    @ApiModelProperty(value = "机翻服务名称[newtranx=新译机翻]")
    private String translation;

    @ApiModelProperty(value = "敏感词库, 多个词库以逗号(,)分隔")
    private String thesaurus;

    @ApiModelProperty(value = "小程序二维码", required = true)
    private String wechatCode;

    public MeetingCreateVo(String name, String[] languages, String transliteration, String translation, String thesaurus) {
        this.name = name;
        this.languages = languages;
        this.transliteration = transliteration;
        this.translation = translation;
        this.thesaurus = thesaurus;
    }
}
