package com.yunjivip.cloud.dubbo.vo.trans;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/5
 */
@Data
public class TransLangYunJiVO {

    private Integer langId;

    private String langNameZh;

    private String langNameEn;

    private String ocr;

    private boolean enabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
