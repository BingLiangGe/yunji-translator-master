package com.yunjivip.cloud.starter.provider.newtranx.dto;


import com.yunjivip.cloud.starter.provider.newtranx.base.Constant;
import io.grpc.netty.shaded.io.netty.util.AttributeKey;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * ClientHead
 *
 * @author wangweibin
 * @date 2018/7/22
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "ClientHead", description = "客户端")
public class ClientHead {

    public static final AttributeKey<ClientHead> CLIENT = AttributeKey.valueOf("client");

    public static final String CACHE_NAMESPACE = "ClientHead";

    @ApiModelProperty(value = "连接标识")
    public String channelId;

    @ApiModelProperty(value = "参会标识")
    private String ticket;

    @ApiModelProperty(value = "昵称")
    private String nickname;

    @ApiModelProperty(value = "扮演角色")
    private Figure figure;

    @ApiModelProperty(value = "职责: admin=管理员,check=校正师,viewer=观众")
    private Constant.UserJobType job;

    @ApiModelProperty(value = "终端类型")
    private Constant.UserAgent userAgent;

    /// ---

    @ApiModelProperty(value = "ID数据库记录ID")
    private String clientId;

    @ApiModelProperty(value = "用户中心用户ID")
    private String userId;

//    @ApiModelProperty(value = "用户名")
//    private String userName;

    @ApiModelProperty(value = "身份[anonymous: 游客, ordinary: 普通会员, vip:VIP会员]")
    private String roleName;

    /// ----

    @ApiModelProperty(value = "是否会议创建人")
    private boolean master;

    @ApiModelProperty(value = "是否是校正师")
    private boolean repairer;

    @ApiModelProperty(value = "会议码")
    private String code;

    @ApiModelProperty(value = "收听音频设置")
    private Constant.AudioType audio;

    @ApiModelProperty(value = "与会时间")
    private Date beginDate;

    @ApiModelProperty(value = "主讲语种")
    private String language;

    @ApiModelProperty(value = "离开时间")
    private Date endDate;

    @ApiModelProperty(value = "离线时间")
    private Date offlineDate;

    @ApiModelProperty(value = "参会状态")
    private Constant.ParticipateStatus participate;

    public ClientHead(String ticket, String nickname, String code) {
        this.ticket = ticket;
        this.nickname = nickname;
        this.code = code;
    }
}
