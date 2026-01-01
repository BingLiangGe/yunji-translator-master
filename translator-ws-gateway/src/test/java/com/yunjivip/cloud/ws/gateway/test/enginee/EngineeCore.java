package com.yunjivip.cloud.ws.gateway.test.enginee;

import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import org.apache.commons.lang3.StringUtils;

import javax.sound.sampled.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Scanner;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class EngineeCore {

    private final String filePath;

    public EngineeCore(String filePath) {
        this.filePath = filePath;
    }

    public void stop() {
        stop.compareAndSet(false, true);
    }

    public ConcurrentLinkedQueue<byte[]> queue = new ConcurrentLinkedQueue<>();


    private AudioFormat audioFormat;
    private TargetDataLine targetDataLine;
    private final AtomicBoolean stop = new AtomicBoolean(false);

    private void stopRecognize() {
        targetDataLine.stop();
        targetDataLine.close();
    }

    private AudioFormat getAudioFormat() {
        float sampleRate = 16000;
        // 8000,11025,16000,22050,44100
        int sampleSizeInBits = 16;
        // 8,16
        int channels = 1;
        // 1,2
        boolean signed = true;
        // true,false
        boolean bigEndian = false;
        // true,false
        return new AudioFormat(sampleRate, sampleSizeInBits, channels, signed, bigEndian);
    }// end getAudioFormat

    public void startRecognize() {
        try {
            // 获得指定的音频格式
            audioFormat = getAudioFormat();
            DataLine.Info dataLineInfo = new DataLine.Info(TargetDataLine.class, audioFormat);
            targetDataLine = (TargetDataLine) AudioSystem.getLine(dataLineInfo);
            new CaptureThread().start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    class CaptureThread extends Thread {
        public void run() {
            //声音录入的权值
            ByteArrayInputStream bais = null;
            AudioInputStream ais = null;
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try {
                targetDataLine.open(audioFormat);
                targetDataLine.start();
                //一次读取320字节音频流

                ais = new AudioInputStream(targetDataLine);
                while (!stop.get()) {
                    byte[] fragment = new byte[320];
                    targetDataLine.read(fragment, 0, fragment.length);
                    queue.offer(fragment);
                    baos.write(fragment);
                }
                //取得录音输入流
                audioFormat = getAudioFormat();
                byte[] audioData = baos.toByteArray();
                bais = new ByteArrayInputStream(audioData);
                ais = new AudioInputStream(bais, audioFormat, audioData.length / audioFormat.getFrameSize());

                System.out.println("开始生成语音文件,录音文件将保存至：" + filePath);
                FileUtil.bytes2File(PcmWavUtil.parse(audioData, 16000), filePath);
                stopRecognize();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                //关闭流
                try {
                    ais.close();
                    bais.close();
                    baos.reset();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public static void main(String[] args) {
        EngineeCore engineeCore = new EngineeCore("/Users/x-tan/Desktop/test.wav");
        engineeCore.startRecognize();
        System.out.println("输入任意字符退出音频录制保存文件！");
        Scanner scanner = new Scanner(System.in);
        if (StringUtils.isNotBlank(scanner.next())) engineeCore.stop();
    }
}