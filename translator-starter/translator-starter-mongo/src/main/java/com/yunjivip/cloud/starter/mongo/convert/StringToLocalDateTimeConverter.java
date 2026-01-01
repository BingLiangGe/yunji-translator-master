package com.yunjivip.cloud.starter.mongo.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * stringToLocalDateTimeConverter
 *
 * @author: X-TAN
 * @date: 2021-06-07 15:39
 */
@ReadingConverter
public class StringToLocalDateTimeConverter implements Converter<String, LocalDateTime> {

    @Override
    public LocalDateTime convert(String source) {
        return LocalDateTime.parse(source, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

}
