package com.yunjivip.cloud.starter.provider.newtranx.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import java.util.Date;
import javax.persistence.Column;
import javax.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;

/**
 * Created by tim on 2017/7/4.
 */
@MappedSuperclass
@Setter
@Getter
public abstract class BaseEntity extends IdEntity {

    @JsonIgnore
    @Column(name = "insert_by")
    @ApiModelProperty("创建人")
    private String insertBy;

    @JsonIgnore
    @Column(name = "insert_date")
    @ApiModelProperty("创建时间")
    private Date insertDate;

    @JsonIgnore
    @Column(name = "update_by")
    @ApiModelProperty("最后修改人")
    private String updateBy;

    @JsonIgnore
    @Column(name = "update_date")
    @ApiModelProperty("最后修改时间")
    private Date updateDate;

    @JsonIgnore
    @Column(name = "is_delete")
    @ApiModelProperty("是否逻辑删除, 0: 有效, 1: 逻辑删除")
    private Integer isDelete;

}
