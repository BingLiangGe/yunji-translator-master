package com.yunjivip.cloud.api.constants;

/**
 * 个人语言状态
 * <p>
 * Created by mike on 2025/05/26
 *
 * @see Enum
 */
public enum PersonalVoiceStatus {
    NOT_START, // 未启动
    READY, // 准备就绪
    STARTED, // 已启动
    STOPED, // 已停止
    CLONING, // 克隆中
    CLONE_FAILED, // 克隆失败
    TRAINING, // 训练中
    TRAIN_FAILED, // 训练失败
    FAILED, // 失败
    SUCCESS; // 成功

    public boolean isCloning() {
        return this != NOT_START && this != SUCCESS
                && this != CLONE_FAILED && this != TRAIN_FAILED && this != FAILED;
    }
}
