package com.yunjivip.cloud.core.enums;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * 系统返回码枚举
 * 0 为成功，9999 服务异常，1开头的code为大多数业务异常消息， 2开头的code为特有业务异常消息
 *
 * @author: X-TAN
 * @date: 2021-04-30 23:44
 */
@NoArgsConstructor
@AllArgsConstructor
public enum ResponseStatus {

    //--------------------------------通用--------------------------------
    OK(0, "成功", "success", "ok"),
    GATEWAY_TIMEOUT(9997, "服务超时", "Gateway Timeout", "gateway.timeout"),
    SERVICE_UNAVAILABLE(9998, "当前服务不可用", "Service Unavailable", "service.unavailable"),
    INTERNAL_SERVER_ERROR(9999, "服务异常", "Internal Server Error", "internal.server.error"),

    //--------------------------------业务相关--------------------------------
    BAD_REQUEST(1000, "请求参数错误", "Bad Request", "bad.request"),
    UNAUTHORIZED(1001, "未授权", "Unauthorized", "unauthorized"),
    NO_ACCESS_TO_RESOURCES(1002, "资源无权限访问", "No access to resources", "no.access.to.resources"),
    FORBIDDEN(1003, "禁止访问", "Forbidden", "forbidden"),
    NOT_FOUND(1004, "资源不存在", "Not Found", "not.found"),
    METHOD_NOT_ALLOWED(1005, "请求方式错误", "Method Not Allowed", "method.not.allowed"),
    PROXY_AUTHENTICATION_REQUIRED(1006, "需要代理授权", "Proxy Authentication Required", "proxy.authentication.required"),
    REQUEST_TIMEOUT(1007, "请求超时,请稍后重试", "Request Timeout", "request.timeout"),
    CONFLICT(1008, "资源已经存在", "Conflict", "conflict"),
    GONE(1009, "资源已被删除", "Gone", "gone"),
    PAYLOAD_TOO_LARGE(1010, "请求的内容太长", "Payload Too Large", "payload.too.large"),
    UNSUPPORTED_MEDIA_TYPE(1011, "不支持的媒体类型", "Unsupported Media Type", "unsupported.media.type"),
    REQUESTED_RANGE_NOT_SATISFIABLE(1012, "请求的范围不符合要求", "Requested range not satisfiable", "requested.range.not.satisfiable"),
    INSUFFICIENT_SPACE_ON_RESOURCE(1013, "资源空间不足", "Insufficient Space On Resource", "insufficient.space.on.resource"),
    LOCKED(1014, "请求的资源已被锁定，请稍后重试", "Locked", "locked"),
    UPGRADE_REQUIRED(1015, "请求接口需要升级才能访问", "Upgrade Required", "upgrade.required"),
    PRECONDITION_REQUIRED(1016, "不满足前置条件", "Precondition Required", "precondition.required"),
    TOO_MANY_REQUESTS(1017, "请求过于频繁，请稍后再试", "Too Many Requests", "too.many.requests"),
    UNAVAILABLE_FOR_LEGAL_REASONS(1018, "因为法律原因，无法展示", "Unavailable For Legal Reasons", "unavailable.for.legal.reasons"),
    ILLEGAL_REQUEST(1019, "非法请求", "Illegal Requests", "illegal.request"),
    APPLICATION_AUTHORIZATION_EXPIRE(1020, "应用授权已过期", "", "application.authorization.expire"),
    ALREADY_ACCESS(1021, "已存在访问", "Already access", "already.access"),
    ABNORMAL_ACCESS(1022, "存在异常访问", "Abnormal access", "abnormal.access"),
    APPLICATION_OFFLINE_CERT_UNSUPPORTED(1023, "应用离线授权不支持", "", "application.offline.cert.unsupported"),
    APPLICATION_OFFLINE_CERT_OVER_LIMIT(1024, "应用离线授权超出配额限制", "", "application.offline.cert.over.limit"),

    //--------------------------------翻译相关--------------------------------
    ASR_NOT_FOUND(2001, "音频识别失败", "", "asr.not.found"),
    TT_NOT_FOUND(2002, "文本翻译失败", "", "tt.not.found"),
    TTS_NOT_FOUND(2003, "音频合成失败", "", "tts.not.found"),
    CHANNEL_NOT_FOUND(2004, "无可用翻译模型", "", "channel.not.found"),
    ASYNC_TRANS_FAIL(2005, "录音转写翻译失败", "", "async.trans.fail"),
    ASYNC_TRANS_NOT_FOUND(2006, "录音转写任务不存在", "", "async.trans.not.found"),
    ASYNC_TRANS_CREATE_TASK_FAIL(2007, "录音转写任务创建失败", "", "async.trans.create.task.fail"),
    APP_INFO_NOT_FOUND(2008, "APP信息不存在", "", "app.info.not.found"),
    APP_NOT_CONFIG_CAPACITY(2009, "APP未开通配置网盘服务", "", "app.not.config.capacity"),
    DEL_FILE_NOT_FOUND(2010, "删除的文件未找到或无权限操作", "", "del.file.not.found"),
    OPERATION_FAILURE(2011, "操作失败", "", "operation.failure"),
    RECORD_NOT_FOUND(2012, "同步记录不存在", "", "record.not.found"),
    ASYNC_TRANS_CREATE_TASK_FAIL_BY_VOICE_FILE_EMPTY(2013, "录音转写任务创建失败，空的音频文件", "", "async.trans.create.task.fail.by.voice.file.empty"),
    OCR_FAIL_MODEL(2015, "错误的OCR识别模型", "", "ocr.fail.model"),
    TT_RECORD_NOT_FOUNT(2016, "未找到该翻译记录", "", "tt.record.not.found"),
    WORD_QUERY_FAIL(2017, "词典查询失败, 请稍后再试", "", "word.query.fail"),
    WORD_PARTICIPLE_FAIL(2018, "分词失败, 请稍后再试", "", "word.participle.fail"),
    LD_NOT_FOUND(2019, "语言检测失败", "", "ld.not.found"),
    DISCONNECT(2020, "断开连接", "", "vt.disconnect"),
    CODEC_INIT_FAIL(2021, "编解码器初始化失败", "", "codec.init.fail"),
    AUDIO_ENCODE_FAIL(2022, "音频编码失败", "", "audio.encode.fail"),
    AUDIO_DECODE_FAIL(2023, "音频解码失败", "", "audio.decode.fail"),
    SERVER_DISCONNECT(2024, "服务端断开连接", "", "server.disconnect"),
    CLIENT_DISCONNECT(2025, "客户端断开连接", "", "client.disconnect"),
    // 声音克隆
    VOICE_CLONE_LANG_NOT_SUPPORTED(2100, "声音克隆不支持此语言", "", "voice.lang.not.supported"),
    VOICE_CLONE_TOO_SHORT(2101, "声音克隆时长或字数太短", "", "voice.clone.too.short"),
    VOICE_CLONE_FAIL(2102, "声音克隆失败", "", "voice.clone.fail"),
    VOICE_TRAIN_FAIL(2103, "声音训练失败", "", "voice.train.fail"),
    VOICE_NOT_CLONED(2104, "声音未克隆", "", "voice.not.cloned"),
    VOICE_CLONING_DELETE_NOT_ALLOWED(2105, "声音克隆中不允许删除", "", "voice.cloning.delete.not.allowed"),

    //--------------------------------用户相关--------------------------------
    USER_LOGIN_PASSWORD_FAIL(4001, "密码错误", "", "user.login.password.fail"),
    VERIFY_CODE_EXPIRE(4002, "验证码失效", "", "verify.code.expire"),
    VERIFY_CODE_FAIL(4003, "验证码错误", "", "verify.code.fail"),
    USER_NOT_FOUND(4004, "用户未注册", "User not registered", "user.not.found"),
    USER_LOCKING_FAIL(4005, "用户被锁定", "", "user.locking.fail"),
    USER_INSUFFICIENT_BALANCE(4006, "余额不足", "", "user.insufficient.balance"),
    USER_INVALIDATION_FAIL(4007, "用户或设备失效", "", "user.invalidation.fail"),
    AUTH_FAIL(4008, "鉴权失败", "Authentication failed", "auth.fail"),
    AUTH_EXISTS(4009, "鉴权已存在", "Authentication exists", "auth.exists"),

    //--------------------------------文件资源相关--------------------------------
    FILE_EXISTS(5001, "文件已上传", "", "file.exists"),
    FILE_NAME_REPEAT(5002, "文件名称重复", "", "file.name.repeat"),

    //--------------------------------设备相关--------------------------------
    DEVICE_NOT_ACTIVATED(6001, "设备未激活", "Device not activated", "device.not.activated"),

    //--------------------------------功能权益相关--------------------------------
    PRIVILEGES_UNAVAILABLE(9001, "权益过期或用尽", "Privileges expire or are used up", "privileges.unavailable"),


    //--------------------------------设备绑定相关--------------------------------
    DEVICE_SHARE_CODE_NOT_EXISTS(10001, "设备共享配对码不存在", "Device share code not exists", ""),
    DEVICE_SHARE_ALREADY_BOUND(10002, "设备已存在绑定", "Device share already bound", ""),
    DEVICE_SHARE_NOT_BOUND(10003, "设备不存在绑定", "Device share not bound", ""),
    DEVICE_SHARE_BIND_NO_ALLOWED(10004, "不允许绑定自身", "Device not allowed to bind self", ""),

    UPLOAD_FILE_NOT_NULL(10011, "上传文件不能为空", "Uploaded file must not be null", "upload.file.not.null"),
    FILE_UPLOAD_FAILE(10012, "文件上传失败", "File upload failed", "file.upload.failed"),

    INVALID_PARAM(10013, "无效的设备 ID", "Invalid device ID", "invalid.device.id"),

    DB_ERROR(10014, "查询设备状态失败，请重试", "Failed to query device status, please try again", "device.status.query.failed"),
    FILE_NOT_FOUND(10015, "文件不存在", "File not found", "file.not.found");

    private int value;

    private String reasonZh;

    private String reasonEn;

    private String i18nKey;

    public int value() {
        return this.value;
    }

    public String reasonZh() {
        return this.reasonZh;
    }

    public String reasonEn() {
        return this.reasonEn;
    }

    public String getI18nKey(){
        return this.i18nKey;
    }

    public static ResponseStatus ofValue(Integer code) {
        for (ResponseStatus value : ResponseStatus.values()) {
            if (value.value == code) {
                return value;
            }
        }
        throw new IllegalArgumentException("未匹配到返回枚举");
    }
}
