package com.yunjivip.cloud.starter.provider.microsfot;

import cn.hutool.core.thread.ThreadUtil;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.basic.FrameAccumulator;
import com.yunjivip.cloud.starter.provider.callback.TransAsrCallback;
import com.yunjivip.cloud.starter.provider.callback.TransCTCallback;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer.AsrConfig;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer.MicrosoftAsr;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import javax.sound.sampled.*;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

@Slf4j
@SuppressWarnings("all")
public class TestMicrosoftAsr implements TransCTCallback {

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

    @SneakyThrows
    private static void startListenFromMicphone(int perBytesRead, Consumer<byte[]> consumer) {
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

        System.out.println("开始录音... 按 q 或 Q 键停止录音");
        AtomicBoolean recording = new AtomicBoolean(true);  // 控制录音是否继续
        // 启动一个线程监听 ESC 键
        Thread keyListenerThread = new Thread(() -> {
            try {
                while (recording.get()) {
                    if (System.in.available() > 0) {
                        char input = (char) System.in.read();
                        if (input == 'q' || input == 'Q') {
                            System.out.println("检测到 " + input + " 键，停止录音...");
                            recording.set(false);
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
            while (recording.get()) {
                bytesRead = audioInputStream.read(buffer, 0, buffer.length);
                if (bytesRead == -1) break; // 录音结束
                consumer.accept(buffer);
            }
        }
        System.out.println("录音结束。");
    }

    private static final FrameAccumulator frameAccumulator = new FrameAccumulator();

    @SneakyThrows
    public static void main(String[] args) {
        String roomId = "ACFDV";
        System.err.println("roomId = " + roomId);
        MicrosoftCTServer.CtConfig ctConfig = MicrosoftCTServer.CtConfig.create().sid(SnowFlake.nextStrId())
                .creator(true).conversationId(roomId).nickname("MIKE")
                .fromLangId(122).fromLangCode("zh-CN")
                .callback(new TestMicrosoftAsr());
        MicrosoftCTServer server = new MicrosoftCTServer(ctConfig);

//        FrameAccumulator.Config config = FrameAccumulator.Config.create()
//                .frameSize(320).build();
//        frameAccumulator.addConfig("test", config, microsoftAsr::write);

//        MicrosoftCTServer.CtConfig ctConfig2 = MicrosoftCTServer.CtConfig.create().sid(SnowFlake.nextStrId())
//                .creator(true).conversationId("JKIDZ").nickname("JACK")
//                .fromLangId(26).fromLangCode("en-US")
//                .toLangId(122).toLangCode("zh-CN")
//                .callback(new TestMicrosoftAsr());
//        MicrosoftCTServer server2 = new MicrosoftCTServer(ctConfig2);
//        System.in.read();

        startListenFromMicphone(40, data -> {
//            frameAccumulator.addFrame("test", data);
            server.write(data);
            ThreadUtil.sleep(1);
        });
        server.close();
    }

    @Override
    public void callback(WsApiCodeEnum action, MessageInfo messageInfo) {
        System.err.println("speakerId: " + messageInfo.getSpeakerId() + ": "
                + messageInfo.getLangId() + " -> " + messageInfo.getTargetLangId()
                + ", isLast: " + messageInfo.isLast() + ", text = " + messageInfo.getData());
    }
}
