package com.yunjivip.cloud.core.enums;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/31
 */
public enum RegisterChannelEnum {

    SDK(2,"SDK"),
    INPUT(1,"INPUT")
    ;

    private int code;

    private String name;

    private RegisterChannelEnum(int code,String name){
        this.code=code;
        this.name=name;
    }


    public int getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
