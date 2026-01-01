package com.yunjivip.cloud.core.fastjson;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.serializer.SerializeConfig;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

/**
 * fastJSON配置类
 *
 * @author: X-TAN
 * @date: 2021-06-07 17:26
 */
public class Config {

    static {
        serializeConfig();
    }

    /**
     * 全局日期格式序列化
     *
     * @return
     */
    private static SerializeConfig serializeConfig() {
        SerializeConfig serializeConfig = SerializeConfig.globalInstance;
        serializeConfig.put(LocalTime.class, LocalTimeSerializer.instance);
        serializeConfig.put(LocalDate.class, LocalDateSerializer.instance);
        serializeConfig.put(LocalDateTime.class, LocalDateTimeSerializer.instance);
        return serializeConfig;
    }

    @Data
    public static class Test {
        private LocalDate localDate;
        private LocalDateTime localDateTime;
        private LocalTime localTime;
        private String text;
        private Date date;
    }

    public static void main(String[] args) {
        Test test = new Test();
        test.setDate(null);
        test.setText("");
        test.setLocalDate(LocalDate.now());
        test.setLocalTime(LocalTime.now());
        test.setLocalDateTime(LocalDateTime.now());
        System.out.println(JSON.toJSONString(test));
    }

}
