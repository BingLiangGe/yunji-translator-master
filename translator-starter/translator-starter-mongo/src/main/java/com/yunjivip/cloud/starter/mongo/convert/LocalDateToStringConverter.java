package com.yunjivip.cloud.starter.mongo.convert;

import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * localDateToStringConverter
 *
 * @author: X-TAN
 * @date: 2021-06-07 15:41
 */
@WritingConverter
public class LocalDateToStringConverter implements Converter<LocalDate, String> {

    @Override
    public String convert(LocalDate source) {
        return source.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
    }
}
