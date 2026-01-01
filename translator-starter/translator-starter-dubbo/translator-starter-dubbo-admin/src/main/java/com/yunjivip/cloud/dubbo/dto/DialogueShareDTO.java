package com.yunjivip.cloud.dubbo.dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

/**
 * @author John
 * @since 2021/10/8 17:15
 */
@Setter
@Getter
@ToString
public class DialogueShareDTO implements Serializable {
    /**
     * seq
     */
    private String seq;
    /**
     * 1 左边 2 右边
     */
    private Integer positionType;
}
