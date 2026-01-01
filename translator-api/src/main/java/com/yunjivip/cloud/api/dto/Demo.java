package com.yunjivip.cloud.api.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author John
 * @since 2021/9/28 11:06
 */
@Data
public class Demo implements Serializable {

    private List<String> strList;
}
