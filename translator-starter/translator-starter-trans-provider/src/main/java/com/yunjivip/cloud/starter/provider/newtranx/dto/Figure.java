package com.yunjivip.cloud.starter.provider.newtranx.dto;

import com.yunjivip.cloud.starter.provider.newtranx.base.Constant;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.persistence.Entity;
import javax.persistence.Table;
import javax.persistence.Transient;
import javax.xml.bind.annotation.XmlRootElement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@Entity
@XmlRootElement
@Table(name = "figure")
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "Figure", description = "扮演角色")
public class Figure extends BaseEntity {

    @ApiModelProperty(value = "会议 ID")
    private String meetingId;

    @ApiModelProperty(value = "会议 Code")
    private String meetingCode;

    @ApiModelProperty(value = "会议名称")
    private String meetingName;

    @ApiModelProperty(value = "称呼")
    private String name;

//    @ApiModelProperty(value = "麦克风序号")
//    private Integer microphone;

    @ApiModelProperty(value = "是否会议主持人")
    private boolean moderator;

    @ApiModelProperty(value = "性别")
    private Constant.SexType sex;

    @ApiModelProperty(value = "使用的语种")
    private String language;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    @Transient
    @ApiModelProperty(value = "是否正在使用")
    private boolean active;
}
