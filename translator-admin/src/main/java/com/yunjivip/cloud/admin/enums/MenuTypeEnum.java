package com.yunjivip.cloud.admin.enums;

import lombok.Getter;

/**
 * 菜单类型枚举
 */
public enum MenuTypeEnum {

    /**
     * 菜单
     */
    MENU(0, "菜单"),
    /**
     * 按钮
     */
    BUTTON(1, "按钮");


    @Getter
    private final Integer code;
    private final String name;

    MenuTypeEnum(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public MenuTypeEnum getByCode(Integer code) {
        MenuTypeEnum[] values = MenuTypeEnum.values();
        for (MenuTypeEnum value : values) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }


}
