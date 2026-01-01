package com.yunjivip.cloud.dubbo.dto;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/24
 */
@Data
@Builder
public class CloudDialogueTransSubPageDTO implements Serializable {

    private String taskId;


    private Integer page;


    private Integer pageSize;
}
