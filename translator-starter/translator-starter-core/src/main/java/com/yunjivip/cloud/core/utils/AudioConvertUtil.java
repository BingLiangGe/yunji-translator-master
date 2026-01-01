package com.yunjivip.cloud.core.utils;


import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.AudioRateEnum;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

@Slf4j
public enum AudioConvertUtil {

    INSTANCE;

    //文件临时存放地址
    private static final String path = System.getProperty("user.dir").concat("/convertFile/");

    private static final ExecutorService pool = Executors.newCachedThreadPool();


    /**
     * FFmpeg转换音频文件
     *
     * @param data              音频内容
     * @param sourceAudioFormat 转换前音频内容格式
     * @param targetAudioFormat 转换后音频内容格式
     * @param audioRate         转换后音频格式采样率
     * @return
     */
    public byte[] formatConvert(byte[] data, AudioFormatEnum sourceAudioFormat, AudioFormatEnum targetAudioFormat, AudioRateEnum audioRate) {
        byte[] body = null;
        String endPath = path + new SimpleDateFormat("MM-dd").format(new Date()) + "/";
        String fileNamePrefix = SnowFlake.nextId() + "";
        String sourceFileName = fileNamePrefix.concat("." + sourceAudioFormat.getValue());
        String targetFileName = fileNamePrefix.concat("." + (targetAudioFormat.equals(AudioFormatEnum.OPUS_OGG) ? "ogg" : targetAudioFormat.getValue()));
        try {
            if (FileUtil.save(endPath, sourceFileName, data)) {
                String command;
                // 转换前音频转换为目标音频文件并设置采样率
                if (AudioFormatEnum.PCM.equals(targetAudioFormat)) {
                    command = String.format("ffmpeg -i %s -f s16le -ar %d -acodec pcm_s16le %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);
                } else if (AudioFormatEnum.OPUS_OGG.equals(targetAudioFormat)) {
                    command = String.format("ffmpeg -i %s -acodec libopus -ar %d %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);
                } else {
                    command = String.format("ffmpeg -i %s -ar %d %s", endPath + sourceFileName, audioRate.getRate(), endPath + targetFileName);
                }
                int n = execCommand(command);
                if (n == 0) {
                    body = FileUtil.getFileByteArray(endPath, targetFileName);
                }
            }
        } catch(Exception e) {
            log.error("文件类型转换失败", e);
        } finally {
            new Thread(() -> FileUtil.del(endPath, targetFileName)).start();
        }
        return body;
    }

    /**
     * @Author ethon
     * @Description 使用线程池异步执行FFmpeg转换
     * @Date 2023/10/9  3:36 PM
     **/
    private int execCommand(String command) {
        //log.info("使用线程池异步执行FFmpeg转换,{}", command);
        Process process = null;
        Future<Integer> executeFuture = null;
        try {
            process = Runtime.getRuntime().exec(command);
            final Process p = process;
            //使用线程池防止Process阻塞
            executeFuture = pool.submit(() -> {
                p.waitFor();
                return p.exitValue();
            });
            return executeFuture.get(5, TimeUnit.SECONDS);
        } catch(Exception e) {
            log.error("java exec liunx command error -> ", e);
            return 1;
        } finally {
            if (executeFuture != null) {
                try {
                    executeFuture.cancel(true);
                } catch(Exception ignore) {
                }
            }
            if (process != null) {
                process.destroy();
            }
        }
    }

    @SneakyThrows
    public static void main(String[] args) {
        byte[] bytes = FileUtil.file2byte("D:/dev/workspace/yj/YunJi-Translator-master/convertFile/06-08/464645292445138944.ogg");
        long l = System.currentTimeMillis();
        byte[] bytes1 = AudioConvertUtil.INSTANCE.formatConvert(bytes, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.WAV, AudioRateEnum.RATE_16000);
        System.out.println(System.currentTimeMillis() - l);
        FileUtil.bytes2File(bytes1, "D:/test/testOgg.wav");
    }
}
