package com.yunjivip.cloud.admin.test;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Collections;
import java.util.Objects;

/**
 * mybatis 代码生成工厂
 *
 * @author: X-TAN
 * @date: 2023-08-22
 */
public class GeneratorTableFactory {
    /**
     * 获取调用类
     *
     * @return
     * @throws ClassNotFoundException
     */
    private static Class<?> getTopClass() throws ClassNotFoundException {
        StackTraceElement[] stackTraceElement = new Exception().getStackTrace();
        // 获取
        StackTraceElement top = stackTraceElement[2];
        return Class.forName(top.getClassName());
    }

    /**
     * 获取生成路径
     *
     * @param clazz
     * @return
     */
    private static String getGeneratorPath(Class<?> clazz) {
        String path = Objects.requireNonNull(clazz.getResource("/")).getPath();
        path = path.substring(0, path.indexOf("/target/test-classes/"));
        System.out.println("输出模块路径：" + path);
        return path;
    }

    /**
     * 获取当前模块的主包名
     *
     * @param clazz
     * @return
     */
    private static String getBasePackage(Class<?> clazz) {
        try {
            String basePackageName = clazz.getPackage().getName();
            if (!basePackageName.contains(".test")) {
                throw new RuntimeException("请在test包下进行代码生成");
            }
            basePackageName = basePackageName.substring(0, basePackageName.lastIndexOf(".test"));
            System.out.println("输出包路径：" + basePackageName);
            return basePackageName;
        } catch (Exception e) {
            throw new RuntimeException("请在test包下进行代码生成");
        }
    }

    /**
     * mybatis 代码生成方法
     * 必须在 test 下执行
     *
     * @param host     数据库连接host
     * @param port     数据库端口
     * @param dbName   库名称
     * @param userName 用户名
     * @param password 密码
     */
    public static void generate(String host, int port, String dbName, String userName, String password) throws ClassNotFoundException {
        // 获取调用类
        Class<?> topClass = getTopClass();
        String generatorPath = getGeneratorPath(topClass);
        String basePackage = getBasePackage(topClass);
        //快速构建 生成mybatis代码
        FastAutoGenerator.create(
                        "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&useJDBCCompliantTimezoneShift=true&useLegacyDatetimeCode=false&serverTimezone=GMT%2B8&allowMultiQueries=true",
                        userName,
                        password
                )
                //全局配置
                .globalConfig(it -> it.author("X-TAN")
                        .disableOpenDir()
                        // 覆盖已生成文件 3.5.3 版本已删除 使用的是 3.5.1
                        .fileOverride()
                        .outputDir(generatorPath + "/src/main/java"))
                //包配置
                .packageConfig(it -> {
                    // 修改生成实体包名
                    it.entity("po")
                            //设置父包名
                            .parent(basePackage)
                            .pathInfo(
                                    Collections.singletonMap(
                                            OutputFile.mapperXml,
                                            generatorPath + "/src/main/resources/mapper"
                                    )
                            );
                })
                .injectionConfig(it -> {
                })
                //策略
                .strategyConfig(
                        (scanner, builder) -> builder.addInclude(scanner.apply("输入表名称，多的请用逗号分隔").split(","))
                                .addTablePrefix("t_", "f_", "p_")
                                .entityBuilder()
                                .disableSerialVersionUID()
                                .enableLombok()
                                // 修改生成实体名称
                                .formatFileName("%s")
                                .build()
                                // mapper 生成通用字段映射，与查询列
                                .mapperBuilder()
                                .enableBaseResultMap()
                                .enableBaseColumnList())
                //使用Freemarker引擎模板，默认的是Velocity引擎模板
                .templateEngine(new FreemarkerTemplateEngine())
                // 不生成控制层
                .templateConfig(builder -> builder.controller(""))
                // 执行
                .execute();
    }
}
