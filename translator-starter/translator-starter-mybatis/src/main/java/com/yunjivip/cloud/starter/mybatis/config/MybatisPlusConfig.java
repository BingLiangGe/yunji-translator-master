package com.yunjivip.cloud.starter.mybatis.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.metadata.TableFieldInfo;
import com.baomidou.mybatisplus.core.metadata.TableInfo;
import com.baomidou.mybatisplus.core.toolkit.ClassUtils;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * mybatis-plus配置类
 *
 * @author: X-TAN
 * @date: 2021-05-01 02:02
 */
public class MybatisPlusConfig {

//    /**
//     * 设置sql的limit为无限制，默认是500
//     * @return
//     */
//    @Bean
//    public PaginationInterceptor paginationInterceptor() {
//        PaginationInterceptor paginationInterceptor = new PaginationInterceptor().setLimit(-1);
//        paginationInterceptor.setCountSqlParser(new JsqlParserCountOptimize(true));
//        return paginationInterceptor;
//    }

    @Bean
    public MybatisPlusInterceptor optimisticLockerInnerInterceptor(){
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor();
        paginationInterceptor.setMaxLimit(-1L); // 设置sql的limit为无限制，默认是500
        interceptor.addInnerInterceptor(paginationInterceptor); // 分页插件
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor()); // 乐观锁插件
        return interceptor;
    }

    /**
     * mybatis-plus 自动填充处理
     *
     * @return {@link MetaObjectHandler}
     * @see com.baomidou.mybatisplus.annotation.FieldFill
     */
    @Bean
    public MetaObjectHandler mybatisPlusAutoFillHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                autoFill(metaObject, true);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                autoFill(metaObject, false);
            }

            private void autoFill(MetaObject metaObject, boolean insert) {
                TableInfo tableInfo = findTableInfo(metaObject);
                for (TableFieldInfo filed : tableInfo.getFieldList()) {
                    if (filed.getFieldFill() != null) {
                        if (insert && (filed.isWithInsertFill())) {
                            fill(metaObject, filed);
                            continue;
                        }
                        if (filed.isWithUpdateFill()) {
                            fill(metaObject, filed);
                        }
                    }
                }
            }

            private void fill(MetaObject metaObject, TableFieldInfo fieldInfo) {
                String fieldName = fieldInfo.getProperty();
                Object autoFillValue;
                Class<?> fileType = metaObject.getSetterType(fieldName);
                if (fileType == LocalDate.class) {
                    autoFillValue = LocalDate.now();
                } else if (fileType == LocalDateTime.class) {
                    autoFillValue = LocalDateTime.now();
                } else {
                    autoFillValue = ClassUtils.newInstance(fileType);
                }
                setFieldValByName(fieldName, autoFillValue, metaObject);
            }
        };
    }
}
