package com.yunjivip.cloud.admin.model.dto;


import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
@Builder
public class SimpleAppInfoDTO {
    /**
     * 对应 cloud_app_info.id
     */
    private Long appId;

    /**
     * 对应 cloud_app_info.app_name
     */
    private String appName;
}
