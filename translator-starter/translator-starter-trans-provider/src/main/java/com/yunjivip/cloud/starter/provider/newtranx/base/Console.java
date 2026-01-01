package com.yunjivip.cloud.starter.provider.newtranx.base;

import java.text.MessageFormat;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Console {

    // 主要(蓝色)
    PRIMARY("\033[34;6m{0}\033[0m"),

    // 成功(绿色)
    SUCCESS("\033[32;6m{0}\033[0m"),

    // 信息(浅蓝)
    INFO("\033[36;6m{0}\033[0m"),

    // 危险(红色)
    DANGER("\033[31;6m{0}\033[0m"),

    // 警告(黄色)
    WARNING("\033[33;6m{0}\033[0m"),

    // 注解(浅灰)
    BLOCKQUOTE("\033[37;6m{0}\033[0m"),

    // 白色
    WHITE("\u001b[30;6m{0}\033[0m"),

    // 紫色
    VIOLET("\033[35;6m{0}\033[0m");

//    // 危险(红色) - 警告(黄色)
//    DANGER_WARNING("\033[31;6m{0}\033[0m : \033[33;6m{1}\033[0m"),
//
//    // 危险(红色) - 警告(黄色) 默认
//    DANGER_WARNING_DEFAULT("\033[31;6m{0}\033[0m : \033[33;6m{1}\033[0m {2}"),

//    SUCCESS_DEFAULT("\033[32;6m{0}\033[0m : {1}");

    private String pattern;

    public void println(String name, String value) {
        System.out.println(MessageFormat.format(this.pattern + ": " + "\033[37;6m{1}\033[0m", name, value));
    }

    public void println(int name, String value) {
        System.out.println(MessageFormat.format(this.pattern + ": " + "\033[37;6m{1}\033[0m", name, value));
    }

    public void println(Object... arguments) {
        System.out.println(MessageFormat.format(this.pattern, arguments));
    }

    public void println(long arguments) {
        System.out.println(MessageFormat.format(this.pattern, arguments));
    }

    public void println(int arguments) {
        System.out.println(MessageFormat.format(this.pattern, arguments));
    }

    public void println(Object arguments) {
        System.out.println(MessageFormat.format(this.pattern, arguments));
    }

    // 改写
    public void reprintln(String... arguments) {
        System.out.print("\r");
        String message = MessageFormat.format(this.pattern, arguments);
        System.out.println(message);
    }

    public void reprintln(String name, String value) {
        System.out.print("\r");
        String message = MessageFormat.format(this.pattern + ": " + "\033[37;6m{1}\033[0m", name, value);
        System.out.println(message);
    }

    public void reprint(String... arguments) {
        System.out.print("\r");
        String message = MessageFormat.format(this.pattern, arguments);
        System.out.print(message);
    }

    public void reprint(String name, String value) {
        System.out.print("\r");
        String message = MessageFormat.format(this.pattern + ": " + "\033[37;6m{1}\033[0m", name, value);
        System.out.print(message);
    }

    ///

    public static void PRINTLN(String name, String value) {
        DANGER.println(name, value);
    }

    public static void REWRITE(String name, String value) {
        System.out.print("\r");
        String message = MessageFormat.format(DANGER.pattern, name, value);
        System.out.print(message);
    }
}


