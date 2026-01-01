package com.yunjivip.cloud.ws.gateway.test.local;

import com.hzh.natives.opus.OpusEncoder;
import lombok.SneakyThrows;

import javax.sound.sampled.*;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * LocalMicrophoneInput 本地麦克风输入
 * <p>
 * Created by mike on 2025/03/20
 */
public class MicrophoneInput {

    // 定义音频参数
    static AudioFormat audioFormat = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED, // 编码格式
            16000,                          // 采样率
            16,                             // 采样位深度
            1,                              // 声道数：单声道
            2,                              // 每个样本的字节数（16 位 = 2 字节）
            16000,                          // 每秒采样数
            false                            // 是否使用大端序
    );

    static int perBytesRead = 640;
    public static final OpusEncoder OPUS_ENCODER = OpusEncoder.getDefault();

    @SneakyThrows
    public static void start(Consumer<byte[]> consumer) {
        // 获取支持指定格式的音频输入设备
        DataLine.Info info = new DataLine.Info(TargetDataLine.class, audioFormat);
        if (!AudioSystem.isLineSupported(info)) {
            System.out.println("不支持该音频格式");
            return;
        }
        TargetDataLine line = (TargetDataLine) AudioSystem.getLine(info);

        // 打开并启动数据行
        line.open(audioFormat);
        line.start();

        System.out.println("开始录音... 输入\n\t1 暂停推流、2 恢复推流\n\tq 或 Q 键结束录音");
        AtomicBoolean pause = new AtomicBoolean(false);  // 是否暂停录音
        AtomicBoolean stop = new AtomicBoolean(false);  // 是否结束录音
        // 启动一个线程监听 ESC 键
        Thread keyListenerThread = new Thread(() -> {
            try {
                while (!stop.get()) {
                    if (System.in.available() > 0) {
                        char input = (char) System.in.read();
                        if (input == '1') {
                            System.out.println("检测到 " + input + " 键，暂停推流...");
                            pause.set(true);
                        } else if (input == '2') {
                            System.out.println("检测到 " + input + " 键，恢复推流...");
                            pause.set(false);
                        } else if (input == 'q' || input == 'Q') {
                            System.out.println("检测到 " + input + " 键，结束录音...");
                            stop.set(true);
                        }
                    }
                }
            } catch (IOException ignored) {
            }
        });
        keyListenerThread.setDaemon(true);  // 设置为后台线程
        keyListenerThread.start();

        // 创建缓冲区，用于存储音频数据
        byte[] buffer = new byte[perBytesRead];
        // 输出 PCM 数据到文件
        try (AudioInputStream audioInputStream = new AudioInputStream(line)) {
            int bytesRead;
            while (!stop.get()) {
                if (!pause.get()) {
                    bytesRead = audioInputStream.read(buffer, 0, buffer.length);
                    if (bytesRead == -1) break; // 录音结束
                    consumer.accept(buffer);
                }
            }
        }
        System.out.println("录音结束。");
    }
}
