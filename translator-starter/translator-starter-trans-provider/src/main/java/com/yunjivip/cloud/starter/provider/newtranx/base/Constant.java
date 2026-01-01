package com.yunjivip.cloud.starter.provider.newtranx.base;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局静态常量定义
 * <p>
 * Created by tim on 17/3/20.
 */
public class Constant {



    public final static String WEBSOCKET_RECONNECT_LOG_TEMPLATE = "type:reconnect, connectionId:{}, language: {}, timestamp: {}, attempts: {}-{}";

    public final static String WEBSOCKET_IDLE_STATE_LOG_TEMPLATE = "type:{}_IDLE, connectionId:{}, language: {}, timestamp: {}";

    // Websocket 上传语音帧, 块大小
    public final static Integer chunkSize = 2730;



    @Getter
    @AllArgsConstructor
    public enum EventType implements ConstantCodeValue {
       /* sentence(0, "识别结果"),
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

        figure(17, "{0}角色{1}"),*/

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
    public enum ParticipateStatus implements ConstantKeyValue {
        online("在线"),
        offline("离线"),
        retreat("退出");

        public String desc;

        public boolean eq(String name) {
            return this.name().equalsIgnoreCase(name);
        }
    }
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

        // 通知 (客户端弹出提示信息 code = 301)
        DUPLICATE(301, "{0}已经存在, 请重新输入"),

        DEPLENISH(301, "{0}"), // 耗尽

        EXPIRED(3011, "{0}"), // 用户到期

        // 全局异常
        UNAUTHORIZED(401, "用户凭证失效"),

        NOT_FOUND(404, "{}不存在或已过期, 请重新输入"),

        FORBIDDEN(500, "{0}"), // 拒绝的

        ERROR(500, "{0}失败"),

        ERROR_OPERATE(500, "{0}"),

        SUCCES_OPERATE(200, "{0}"),

        USER_PASSWORD_INVALID(2001, "用户名或密码无效!"),

        ASR_UNAVAILABLE(5013, "语音识别引擎连接失败"),

        /**
         * 特殊
         */

//        /// 会议
//        MEETING_JOIN_CODE_NOTNULL(5051, "会议编码不可为空!"),
//
//        MEETING_JOIN_NAME_NOTNULL(5052, "昵称不可为空!"),
//
//        MEETING_USER_AGENT_NOTNULL(6001, "终端类型不能为空!"),
//
//        MEETING_JOIN_NAME_DUPLICATE(5053, "该昵称已被本次会议其他人使用，请更换其他的试试。"),
//
//        MEETING_USER_FULL(5054, "当前会议人数已满"),
//
//        MEETING_CODE_INVALID(5055, "此编码已经过期，请确认后重新输入!"),
//
//        MEETING_USER_NOT_EXIST(5056, "没有在会议中找到该用户，请确认后重新输入！"),
//
//        MEETING_USER_OFFLINE(5060, "用户已离线, 不能执行该操作！"),
//
//        MEETING_USER_NOT_FLUX(5057, "普通用户一个月最多创建[ %d ]次会议, 您的流量已用完!"),
////        MEETING_CODE_INVALID(1001, "会议中没有找到 [] 用户"),
//
//        MEETING_RUNTIME_CLOSE_ERROR(5058, "会议关闭失败"),
//
//        MEETING_COUNT_MAX_ONE(5059, "一个用户只能创建一个会议"),
//
//        // 语言对
//        MEETING_LANGUAGE_PAIRS_SRCLANG_NOT_MODIFY(5061, "语言对原语言不能修改"),
//
//        MEETING_LANGUAGE_PAIRS_ID_NOTNULL(5062, "语言对的ID不能为空"),
//
//        MEETING_LANGUAGE_PAIRS_NOT_EXIST(5063, "该语言对不属于该会议"),
//
//        MEETING_LANGUAGE_NOT(5064, "本次会议不支持该语种"),
//
//        MEETING_LANGUAGE_NOT_CHANGE(5065, "切换语种与当前语种相同无须切换"),
//
//        MEETING_LANGUAGE_PREFERRED_DUPLICATE(5082, "不能修改语言对Preferred项"),
//
//        // Microphone
//        MEETING_MICROPHONE_NOT_USE(5066, "麦克风未被占用"),
//
//        MEETING_MICROPHONE_NOT_ME_USE(5068, "麦克风非本人持有无须释放"),
//
//        MEETING_MICROPHONE_USE(5069, "麦克风被占用"),
//
//        MEETING_QRCODE_PARSE(5071, "解析二维码失败"),
//
//        MEETING_MICROPHONE_DISABLED(5072, "您被禁言不能获取麦克风"),
//
//        MEETING_RUNTIME_EXP_ERROR(5081, "导出会议纪要失败"),
//
//        /// 用户
//        USER_NOT_EXIST(5030, "用户不存在"),
//
//        USER_NOT_REGISTER(5031, "非注册用户"),
//
//        USER_NOT_ANONYMOUS_HANDLE(5032, "游客不能执行此操作, 请确认后重试!"),
//
//        USER_RUNTIME_REMOTE_ERROR(5033, "加载用户失败, 请重试"),
////        USER_JSON_DUPLICATE_ERROR(5034, "用户不能同时参加"),
//
//        /// 系统
//        SYSTEM_DISABLE_DELETE(5020, "系统默认数据不能删除"),
//
//        SYSTEM_SYNTHESIS_NOT_SUPPORT(5021, "本服务未支持[  ]语单合成调用"),
//
//        SYSTEM_TRANSLATE_NOT_SUPPORT(5022, "本服务未支持[  ]机翻调用"),
//
//        SYSTEM_TRANSLITERATION_NOT_SUPPORT(5023, "本服务未支持[  ]转写调用"),
//
//        SYSTEM_SYNTHESIS_RUNTIME_ERROR(5024, "调用[]语音合成失败"),
//
//        SYSTEM_TRANSLITERATION_NOT_EXIST(5025, "转写服务[]未找到相应的实例"),
//
//        SYSTEM_SYNTHESIS_ACCESS_TOKEN_RUNTIME_ERROR(5026, "获取[]语音合成Token失败"),

        /// 数据类型
        DATATYPE_URL_PARSE(5010, "不是有效的URL格式"),

        DATATYPE_DATE_PARSE(5011, "不是有效的日期格式"),

        DATATYPE_CONVERSION(5012, "对象类型转换失败");

        private Integer code;
        private String desc;

        public String getCodeString() {
            return String.valueOf(this.code);
        }

        public boolean eq(int code) {
            return this.code == code;
        }

    }

}
