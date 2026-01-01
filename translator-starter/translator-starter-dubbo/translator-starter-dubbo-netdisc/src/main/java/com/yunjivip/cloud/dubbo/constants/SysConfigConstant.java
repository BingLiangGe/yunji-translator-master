package com.yunjivip.cloud.dubbo.constants;

/**
 * @Description: 系统参数常量类
 * @Author: PX
 * @Date: 2021/9/22 12:00
 */
public class SysConfigConstant {
    /**
     * 参数类型
     */
    public static class ParamType {
        //网盘容量
        public static final String CAPACITY = "CAPACITY";
        public static final String APP_USER_CAPACITY = "APP_USER_CAPACITY";
    }

    /**
     * 参数key键
     */
    public static class ParamKey {
        // 网盘服务器总容量10T单位byte
        public static final String TOTAL_SERVER_CAPACITY = "TOTAL_SERVER_CAPACITY";
        // 网盘服务器预警值1T单位byte
        public static final String SERVER_CAPACITY_THRESHOLD = "SERVER_CAPACITY_THRESHOLD";
        // 三方用户初始网盘容量512M单位byte
        public static final String INITIAL_CAPACITY = "INITIAL_CAPACITY_";
        // 三方用户网盘预警值400M单位byte
        public static final String CAPACITY_THRESHOLD = "CAPACITY_THRESHOLD_";
    }
}
