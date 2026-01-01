package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Description: 删除同声传译/批量删除（删除整个对话会把对话的子集一并删除）
 * @Author: PX
 * @Date: 2021/9/18 14:49
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudSyncRecordDelDTO implements Serializable {
    /**
     * 删除的同声传译id集合
     */
    @NotNull
    private List<Long> delIdList;
    /**
     * 三方用户唯一标识
     */
    @NotNull
    private String userId;

    /**
     * AppID
     */
    private Long appId;

    /**
     * 删除文件总共的大小
     */
    private Long delFileSize;
}
