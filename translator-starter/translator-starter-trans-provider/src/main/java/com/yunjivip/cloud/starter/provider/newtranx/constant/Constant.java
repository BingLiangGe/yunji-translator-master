package com.yunjivip.cloud.starter.provider.newtranx.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局静态常量定义
 * <p>
 * Created by tim on 17/3/20.
 */
public class Constant {

    /// Server

    public final static String SERVER_READER_LOG_TEMPLATE = "type: server-reader,timestamp: {}, content: {}";

    public final static String SERVER_WRITER_LOG_TEMPLATE = "type: server-writer,timestamp: {}, content: {}";

    public final static String SERVER_WRITER_TRANSLATED_LOG_TEMPLATE = "type: server-writer,timestamp: {}, content: MT[{}] {}-{}={}";

    public final static String SERVER_WRITER_SYNTHESIS_LOG_TEMPLATE = "type: server-writer,timestamp: {}, content: TTS[{}] {}={}";

    /// Client

    public final static String CLIENT_CONNECT_LOG_TEMPLATE = "type: {}-connect,connectionId: {}, timestamp: {}, url: {}, corpus: {}, Duration: {}";

    public final static String CLIENT_CLOSE_LOG_TEMPLATE = "type: {}-close, connectionId: {}, timestamp: {}";

    public final static String CLIENT_WRITE_LOG_TEMPLATE = "type: {}-write, connectionId: {}, timestamp: {}, content: {}";

    public final static String CLIENT_READER_LOG_TEMPLATE = "type: {}-reader, connectionId: {}, timestamp: {}, content: {}";


    // Webscoket
    public final static String WEBSOCKET_STATE_LOG_TEMPLATE = "{}[{}] - connectionId:{}, language: {}, Status: {}, timestamp: {}";

    public final static String WEBSOCKET_RECONNECT_LOG_TEMPLATE = "type:reconnect, connectionId:{}, language: {}, timestamp: {}, attempts: {}-{}";

    public final static String WEBSOCKET_IDLE_STATE_LOG_TEMPLATE = "type:{}_IDLE, connectionId:{}, language: {}, timestamp: {}";

    /// HTTP
    public final static String HTTP_LOG_TEMPLATE = "{} {} Status: {}, Phrase: {}, Duration: {}";

    // Websocket 上传语音帧, 块大小
    public final static Integer chunkSize = 2730;

    /*// Cache

    /// 业务常量定义

    @Getter
    @AllArgsConstructor
    public enum SexType implements ConstantKeyValue {
        male("男性"),
        female("女性");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }


    @Getter
    @AllArgsConstructor
    public enum UserServices implements ConstantKeyValue {
        EXPORT("导出会议"),
        CREATE("创建会议"),
        SPROGRAMSAW("小程序观看");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }


    @Getter
    @AllArgsConstructor
    public enum UserType implements ConstantKeyValue {
        anonymous("游客", 1),
//        registered("注册用户", 1),
//        ordinary("普通会员", 1),
//        vip("VIP会员", 2),

//        ordinary : 普通用户
//        company_manager： 企业管理员
//        admin： 超级管理员
//        company： 企业员工

        ordinary("普通用户", 1),
        company("企业用户", 2),
        company_manager("企业管理员", 3),

        tester("测试工程师", 6),
        admin("超级管理员", 7),

        root("终极管理员", 9);

        public String desc;

        public Integer weight;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum VersionUpdateType implements ConstantKeyValue {
        force("强制更新"),
        choice("选择更新");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum RedressType implements ConstantKeyValue {
        history("历史"),
        manual("手动"),
        automatic("自动");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum FragmentType implements ConstantKeyValue {
        SORUCE(0, "原文"),
        TRANSLATED(1, "译文"),
        CORPUS(3, "原音切片");

        public Integer code;
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }

        public boolean eq(int code) {
            return this.code == code;
        }
    }

    @Getter
    @AllArgsConstructor
    public enum UserJobType implements ConstantKeyValue {
        admin("管理员"),
        check("校正师"),
        viewer("观众");

        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum UserAgent implements ConstantKeyValue {
        pc("PC终端"),
        wechat("小程序"),
        h5("Html5");

        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum UserStatus implements ConstantKeyValue {
        enable("有效"),
        pause("暂停");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum DeductionStatus implements ConstantKeyValue {
        YES("已扣除"),
        NO("未扣除"),
        ERROR("扣除失败");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum ParticipateStatus implements ConstantKeyValue {
        online("在线"),
        offline("离线"),
        retreat("退出");

        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum MeetingStatus implements ConstantKeyValue {
        running("进行中"),
        timeend("到时已结束"),
        handend("手动已结束");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum AudioType implements ConstantKeyValue {
        original("主讲原音"),
        machine("机译音"),
        manual("人译音");
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    @Getter
    @AllArgsConstructor
    public enum EventType implements ConstantCodeValue {
        sentence(0, "识别结果"),
        translated(1, "译文消息"),
        synthesis(2, "语音合成消息"),
        tips(3, "提示消息"),

        finish(10, "会议结束"),
        kickout(11, "踢出会议"),
        retreat(12, "退出会议"),
        ejection(13, "该会议已经被其他终端接管"),

        useronlie(14, "{0}已上线"),
        useroffline(15, "{0}已离线"),
        userretreat(16, "{0}已退出"),

        figure(17, "{0}角色{1}"),

        connected(9, "会议室连接成功"),

//        speak(12, "允许发言"),
//        nospeak(13, "禁止发言"),
//
//        snatchopen(14, "允许抢麦"),
//        snatchclose(15, "禁止抢麦"),
//
//        speakrelease(16, "麦已释放"),

//        microphone(17, "麦状态变更"),

        //        clear(19, "清屏"),
        throwable(20, "异常信息");

        public Integer code;
        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }

    /// 系统常量定义

    *//**
     * 警戒线参数
     *//*
//    @Getter
//    @AllArgsConstructor
//    public enum PicketLine {
//        UCENTER(100);
//
//        long millisecond;
//    }

    *//**
     * 警戒线参数
     *//*
    @Getter
    @AllArgsConstructor
    public enum Protocol implements ConstantKeyValue {
        WEBSCOKET("websocket协议"),
        RESTFUL("restful协议");

        String desc;
    }

    *//**
     * 搜索条匹配方式定义
     *//*
    @Getter
    @AllArgsConstructor
    public enum ConditionType implements ConstantKeyValue {
        EQ("等于"),
        LIKE("匹配"),
        GT("大于"),
        LT("小于"),
        GTE("大于等于"),
        LTE("小于等于"),
        NOTEQ("不等于");
        private String desc;
    }*/

    /**
     * 响应码定义
     */
   @Getter
    @AllArgsConstructor
    public enum ResultCode implements ConstantCodeValue {
        /**
         * 常规
         */
        SUCCESS(200, "{0}成功"),

        ERROR(500, "{0}失败"),

        ERROR_OPERATE(500, "{0}");


        private Integer code;
        private String desc;

        public String getCodeString() {
            return String.valueOf(this.code);
        }

        public boolean eq(int code) {
            return this.code == code;
        }

    }
    /*
    *//**
     * 响应码定义
     *//*
    @Getter
    @AllArgsConstructor
    public enum TrieType implements ConstantKeyValue {
        Pinyin("拼音替换", 1),
        Repair("词语替换", 2),
        Restricted("敏感词", 3);

        private String desc;
        private int weight;
    }*/
}
