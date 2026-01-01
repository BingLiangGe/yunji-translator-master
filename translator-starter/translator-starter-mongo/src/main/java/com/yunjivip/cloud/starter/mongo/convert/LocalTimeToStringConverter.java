package com.yunjivip.cloud.starter.mongo.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * localTimeToStringConverter
 *
 * @author: X-TAN
 * @date: 2021-06-07 15:43
 */
@WritingConverter
public class LocalTimeToStringConverter implements Converter<LocalTime, String> {
    @Override
    public String convert(LocalTime source) {
        return source.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }
}
