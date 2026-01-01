package com.yunjivip.cloud.dubbo.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @author John
 * @since 2021/9/27 10:19
 */
@Data
public class TransAsyncVO implements Serializable {

    private Map<String,Object> headerList;

    private Long totalTime;

    private String language;

    private String title;

    private String createTime;

    private List<Map<String,Object>> mapList;
}
