package com.yunjivip.cloud.dubbo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Description: 修改网盘同步记录的文件名
 * @Author: PX
 * @Date: 2021/9/25 11:21
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CloudSyncRecordRenameDTO implements Serializable {
    /**
     * 记录id
     */
    @NotNull
    private Long id;

    /**
     * 新的记录文件名称
     */
    @NotBlank
    private String newName;

    /**
     * 用户id
     */
    @NotNull
    private String userId;
}
