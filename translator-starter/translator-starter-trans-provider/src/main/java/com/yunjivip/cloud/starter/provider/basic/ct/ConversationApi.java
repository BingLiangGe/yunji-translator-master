package com.yunjivip.cloud.starter.provider.basic.ct;

import java.io.Closeable;

/**
 * ConversationApi 对话api
 * <p>
 * Created by mike on 2025/04/22
 */
public interface ConversationApi extends Closeable {

    /**
     * 获取对话id
     */
    String getConversationId();

    /**
     * 开始对话
     */
    void startConversation();

    /**
     * 离开对话
     */
    void leaveConversation();

    /**
     * 结束对话
     */
    void endConversation();

    /**
     * 锁定对话
     */
    void lockConversation();

    /**
     * 解锁对话
     */
    void unlockConversation();

    /**
     * 添加用户
     *
     * @param userId            用户id
     * @param langId            语言ID
     * @param voiceSignature    语音签名
     */
    void addUser(String userId, Integer langId, String voiceSignature);

    /**
     * 移除用户
     *
     * @param userId 用户id
     */
    void removeUser(String userId);

    /**
     * 静音用户
     *
     * @param userId 用户id
     */
    void muteUser(String userId);

    /**
     * 取消用户静音
     *
     * @param userId 用户id
     */
    void unmuteUser(String userId);

    /**
     * 将所有用户静音
     */
    void muteAllUser();

    /**
     * 取消所有用户静音
     */
    void unmuteAllUser();

    /**
     * 发送文本消息
     */
    void sendTextMessage(String message);
}
