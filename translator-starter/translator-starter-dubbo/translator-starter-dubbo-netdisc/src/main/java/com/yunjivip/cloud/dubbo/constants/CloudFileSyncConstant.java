package com.yunjivip.cloud.dubbo.constants;

/**
 * @Description: 网盘文件同步常量类
 * @Author: PX
 * @Date: 2021/9/24 17:07
 */
public class CloudFileSyncConstant {
    /**
     * 模块类型：1语音速记、2录音转写、3拍照翻译、4对话翻译、5文本翻译、6同声传译
     */
    public static class Model {
        public static final Integer VOICE_SHORTHAND = 1;
        public static final Integer TRANS_ASYNC_TASK = 2;
        public static final Integer PHOTO_TRANS = 3;
        public static final Integer DIALOGUE_TRANSLATE = 4;
        public static final Integer TEXT_TRANSLATION = 5;
        public static final Integer SIMULTANEOUS_INTERPRETING = 6;
    }

    /**
     * 操作类型：1功能，2导出同步
     */
    public static class Type {
        public static final Integer FUNCTION = 1;
        public static final Integer EXPORT_SYNC = 2;
    }

    /**
     * 文件类型，1：文档，2：音频
     */
    public static class FileType {
        public static final Integer DOCUMENT = 1;
        public static final Integer VOICE_BAND = 2;
    }
}
