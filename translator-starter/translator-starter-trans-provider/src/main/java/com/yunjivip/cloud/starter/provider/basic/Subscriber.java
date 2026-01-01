package com.yunjivip.cloud.starter.provider.basic;

import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberBindDto;
import com.yunjivip.cloud.starter.provider.basic.dto.SubscriberStartDto;
import lombok.Getter;
import lombok.SneakyThrows;
import lombok.extern.log4j.Log4j2;
import okhttp3.WebSocket;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;

import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * 网优观察者
 *
 * @author: X-TAN
 * @date: 2021-05-08 14:38
 */
@Log4j2
public abstract class Subscriber {
    /**
     * 识别结果
     */
    @Getter
    protected StringBuffer result = new StringBuffer();
    /**
     * socket 连接
     */
    protected WebSocket webSocket;
    /**
     * 链接唯一标识
     */
    @Getter
    protected String sid;

    /**
     * 可能会用到的锁
     */
    private final Object reconnectLock = new Object();

    @Getter
    protected SubscriberStartDto startDto;

    /**
     * 每次 start 会创建一个定时任务监听器，end 时销毁关闭
     */
    @Getter
    protected Disposable disposable;

    /**
     * 缓存流
     */
    @Getter
    protected final ByteArrayOutputStream stream = new ByteArrayOutputStream();

    /**
     * 缓冲队列
     */
    protected final Queue<byte[]> byteQueue = new ConcurrentLinkedQueue<>();
    /**
     * 是否连接
     */
    protected final AtomicBoolean connected = new AtomicBoolean(false);

    /**
     * 是否结束
     */
    protected AtomicBoolean isEnd = new AtomicBoolean(false);

    /**
     * @see com.yunjivip.cloud.core.enums.WsApiCodeEnum
     */
    @Getter
    protected String action;

    /**
     * @see com.yunjivip.cloud.core.enums.TranslationModeEnum
     */
    @Getter
    protected String mode = TranslationModeEnum.ASR.name();

    /**
     * 重新连接
     */
    protected abstract void reconnect();

    /**
     * 清理当前 webSocket 对象中的数据
     */
    protected void release() {
        this.isEnd.set(false);
        this.byteQueue.clear();
        this.sid = null;
        this.startDto = null;
        this.result = new StringBuffer();
        this.stream.reset();
        this.disposable.dispose();
    }

    /**
     * 改变连接状态
     */
    public void changeConnected(Consumer<AtomicBoolean> consumer) {
        consumer.accept(this.connected);
    }

    /**
     * 关闭连接
     */
    public void close() {
        log.info("主动退出连接:{}", this.sid);
        this.webSocket.close(1001, "断开连接");
        this.webSocket = null;
        this.connected.compareAndSet(true, false);
        release();
    }

    /**
     * 给订阅的长连接绑定数据
     *
     * @param bind
     * @return
     */
    public abstract void bind(SubscriberBindDto bind);

    /**
     * 发送第三方开始拾音请求
     *
     * @param start
     * @return
     */
    public void start(SubscriberStartDto start) {
        // 子类先做逻辑，子类逻辑做完后，需要调用父类方法
        /**
         * 指定时间 毫秒送一次 asr 数据
         */
        this.startDto = start;
        disposable = Flux.interval(Duration.ofMillis(this.startDto.getLimitSendThirdAsrStreamIntervalTime())).map(it -> send()).subscribe();
    }

    /**
     * 积攒数据
     *
     * @param bytes
     */
    @SneakyThrows
    public void send(byte[] bytes) {
        Integer limitSendThirdAsrStreamSize = getStartDto().getLimitSendThirdAsrStreamSize();
        // 如果传输的数据刚好满足设置的数据大小，直接放入队列
        if (bytes.length == limitSendThirdAsrStreamSize) {
            byteQueue.offer(bytes);
            return;
        }
        // 如果不满足第三方的要求，先写入缓存流
        stream.write(bytes);
        // 写入后判断这个流的大小是否大于设置的大小，如果没有 >= 指定的大小，无法从里面进行截取，因此直接返回
        if (stream.size() < limitSendThirdAsrStreamSize) {
            return;
        }
        // 从 byteArrayOutputStream 中读取数据到所有的 byteArray
        byte[] bytesToSend = stream.toByteArray();
        // 按照第三方的要求切割出固定大小的数据流分片
        byte[] dataToSend = new byte[limitSendThirdAsrStreamSize];
        // 从总的缓冲流将指定大小的数据 copy 成新的数据流分片
        System.arraycopy(bytesToSend, 0, dataToSend, 0, limitSendThirdAsrStreamSize);
        // 将数据流分片加入到队列
        byteQueue.offer(dataToSend);
        // 从 byteArrayOutputStream 中移除已经读出的数据
        // 重置这个流
        stream.reset();
        //  将当前 byteArrayOutputStream 中剩余的数据写入到 重置后的 byteArrayOutputStream 中
        stream.write(bytesToSend, limitSendThirdAsrStreamSize, bytesToSend.length - limitSendThirdAsrStreamSize);
    }

    /**
     * 声明输送数据完毕
     */
    public void end() {
        this.isEnd.compareAndSet(false, true);
    }

    /**
     * 按照三方规范定时输送数据
     */
    protected abstract Flux<Void> send();

    /**
     * 回传当前 websocket 制作好的消息
     *
     * @param messageInfo
     */
    public abstract void subscribe(MessageInfo messageInfo);


    /**
     * 判断是否连接已经丢失，如果已经丢失则重新建立连接
     */
    protected void checkConnectedAndReconnect() {
        // 如果断开则进行重新连接
        if (this.connected.get()) {
            return;
        }
        synchronized (this.reconnectLock) {
            if (this.connected.get()) {
                return;
            }
            try {
                reconnect();
            } catch (Exception e) {
                log.error("连接订阅者 -> 异常：", e);
            }
        }
    }
}
