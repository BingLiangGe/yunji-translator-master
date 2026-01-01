package com.yunjivip.cloud.admin.model.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotBlank;

import javax.validation.constraints.Pattern;
import java.io.Serializable;

/**
 * 设备入库VO（用于传输设备入库或更换渠道相关参数）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceInStorageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 设备编号（唯一标识设备的标记，一般为设备序列号或标签）
     */
    private String deviceTag;

    /**
     * 渠道ID（表示设备所在的区域编号，关联区域配置表）
     */
    private Integer regionId;

    /**
     * 备注信息（用于记录该设备入库的附加说明）
     */
    private String remark;

    /**
     * 应用ID（关联当前设备所属的应用系统或业务线）
     */
    private Long appId;

}
