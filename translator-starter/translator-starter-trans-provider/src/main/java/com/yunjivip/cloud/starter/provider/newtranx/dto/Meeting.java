package com.yunjivip.cloud.starter.provider.newtranx.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;


/**
 * Meeting
 *
 * @author wangweibin
 * @date 2018/7/27
 */
@Entity
@Setter
@Getter
@XmlRootElement
@Table(name = "meeting")
@ApiModel(value = "Metting", description = "会议")
public class Meeting extends BaseEntityFlux {

    @ApiModelProperty(value = "会议名称")
    private String name;

    @ApiModelProperty(value = "会议编码, 生成规则")
    private String code;

    @ApiModelProperty(value = "租户ID")
    private String tenantId;

    @ApiModelProperty(value = "租户名称")
    private String tenantName;

    @ApiModelProperty(value = "小程序二维码")
    private String wechatCode;

    @ApiModelProperty(value = "会议中所使用到的语种 # 最多三种")
    private String[] languages;

    @ApiModelProperty(value = "会议创建人ID")
    private String createUserId;

    @ApiModelProperty(value = "会议创建人")
    private String createName;

    @ApiModelProperty(value = "会议创建人真实姓名")
    private String createRealName;

    @ApiModelProperty(value = "会议开始时间")
    private Date beginDate;

    @ApiModelProperty(value = "首次接入时间")
    private Date firstJoinTime;

    @ApiModelProperty(value = "会议结束时间")
    private Date endDate;

    @ApiModelProperty(value = "预计会议结束时间")
    private Date predictEndDate;

    @ApiModelProperty(value = "会议状态[进行中, 手动结束会议, 到时结束会议]")
    private String status;

    @ApiModelProperty(value = "会议状态描述")
    private String statusDesc;

    @ApiModelProperty(value = "客户端本地配置文件")
    private String configFile;

    /// 服务

    @ApiModelProperty(value = "转写服务名称[microsoft=微软]")
    private String transliteration;

    @ApiModelProperty(value = "机翻服务名称[newtranx=新译机翻]")
    private String translation;

    @ApiModelProperty(value = "语音合成服务名称[microsoft=微软语音合成]")
    private String synthesis;

    @ApiModelProperty(value = "收听音频设置")
    private String audio;

    // 费用扣除状态
    @ApiModelProperty(value = "会议时长是否扣除")
    private String deduction;

    @ApiModelProperty(value = "扣除失败原因")
    private String deductionReason;

    @ApiModelProperty(value = "扣除调用时间戳")
    private Date deductionTime;

    /// 校正配置

    @ApiModelProperty(value = "原文延迟", notes = "校正结果和字幕结果呈现延迟, 原文延迟")
    private Integer srcTextDelayed;

    @ApiModelProperty(value = "译文延迟", notes = "校正结果和字幕结果呈现延迟, 译文延迟")
    private Integer tgtTextDelayed;

    @ApiModelProperty(value = "识别结果达到多少自动调机翻", notes = "-1: 按句翻译, 字数: ASR 结果达到该字数后立即调用机翻")
    private Integer translateWordNumber;

    @ApiModelProperty(value = "校正后译文是否容许机翻结果修改", notes = "校正后的原文重新机翻后的结果，是否可以更新被校正师修改过的译文。")
    private boolean repairTranslate;

    @ApiModelProperty(value = "敏感词库, 多个词库以逗号(,)分隔")
    private String thesaurus;

    /// 服务使用限制

    @ApiModelProperty(value = "容许会议时长")
    private Long duration;

}
