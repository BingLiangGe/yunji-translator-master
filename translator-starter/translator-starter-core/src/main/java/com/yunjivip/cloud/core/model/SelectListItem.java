package com.yunjivip.cloud.core.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 下拉框列表对象
 *
 * @author: X-TAN
 * @date: 2021-05-31 15:01
 */
@Data
public class SelectListItem implements Serializable {

    private Serializable id;

    private Serializable value;

    public static SelectListItem builder(Serializable id, Serializable value) {
        SelectListItem item = new SelectListItem();
        item.setId(id);
        item.setValue(value);
        return item;
    }
}
