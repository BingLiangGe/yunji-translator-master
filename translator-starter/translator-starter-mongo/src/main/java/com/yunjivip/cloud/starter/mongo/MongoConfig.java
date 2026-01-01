package com.yunjivip.cloud.starter.mongo;

import com.yunjivip.cloud.starter.mongo.convert.*;
import org.springframework.context.annotation.Bean;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.data.mongodb.core.convert.*;
import org.springframework.data.mongodb.core.mapping.MongoMappingContext;

/**
 * mongo配置类
 *
 * @author: X-TAN
 * @date: 2021-05-26 11:13
 */
public class MongoConfig {

    @Bean
    public MappingMongoConverter mappingMongoConverter(MongoDatabaseFactory factory, MongoMappingContext context) {
        DbRefResolver dbRefResolver = new DefaultDbRefResolver(factory);
        MappingMongoConverter mappingConverter = new MappingMongoConverter(dbRefResolver, context);
        mappingConverter.setCustomConversions(mongoCustomConversions());
        mappingConverter.setTypeMapper(new DefaultMongoTypeMapper(null));
        return mappingConverter;
    }

    /**
     * 添加自定义转换器
     *
     * @return
     */
    private MongoCustomConversions mongoCustomConversions() {
        return MongoCustomConversions.create(mongoConverterConfigurationAdapter -> {
            mongoConverterConfigurationAdapter.registerConverter(new LocalDateTimeToStringConverter());
            mongoConverterConfigurationAdapter.registerConverter(new LocalDateToStringConverter());
            mongoConverterConfigurationAdapter.registerConverter(new LocalTimeToStringConverter());
            mongoConverterConfigurationAdapter.registerConverter(new StringToLocalDateTimeConverter());
            mongoConverterConfigurationAdapter.registerConverter(new StringToLocalDateConverter());
            mongoConverterConfigurationAdapter.registerConverter(new StringToLocalTimeConverter());
        });
    }
}
