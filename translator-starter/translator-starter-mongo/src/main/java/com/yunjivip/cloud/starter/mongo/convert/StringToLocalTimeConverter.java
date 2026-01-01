package com.yunjivip.cloud.starter.mongo.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * stringToLocalTimeConverter
 *
 * @author: X-TAN
 * @date: 2021-06-07 15:42
 */
@ReadingConverter
public class StringToLocalTimeConverter implements Converter<String, LocalTime> {
    @Override
    public LocalTime convert(String source) {
        return LocalTime.parse(source, DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
