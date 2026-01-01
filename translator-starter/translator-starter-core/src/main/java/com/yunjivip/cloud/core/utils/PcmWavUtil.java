package com.yunjivip.cloud.core.utils;

import lombok.SneakyThrows;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PcmWavUtil {

    /**
     * pcm 转 wav
     *
     * @param pcm
     * @param sampleRate 采样率
     * @throws Exception
     */
    @SneakyThrows
    public static byte[] parse(byte[] pcm, Integer sampleRate) {
        int sampleSizeInBits = 16;
        int channels = 1;
        boolean signed = true;
        boolean bigEndian = false;

        AudioInputStream audioInputStream = null;
        try {
            AudioFormat af = new AudioFormat(sampleRate, sampleSizeInBits, channels, signed, bigEndian);
            ByteArrayOutputStream wavBaos = new ByteArrayOutputStream();
            audioInputStream = new AudioInputStream(new ByteArrayInputStream(pcm), af, pcm.length);
            AudioSystem.write(audioInputStream, AudioFileFormat.Type.WAVE, wavBaos);
            return wavBaos.toByteArray();
        } finally {
            if (audioInputStream != null) {
                audioInputStream.close();
            }
        }
    }

    /**
     * wav转pcm
     *
     * @param wav
     * @return
     */
    public static byte[] wavToPcm(byte[] wav) {
        try {
            //wav 和pcm的区别就是wav在pcm的前面多了44字节
            byte[] bytes = Arrays.copyOfRange(wav, 44, wav.length);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            baos.write(bytes);
            baos.flush();
            baos.close();
            return baos.toByteArray();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isWav(byte[] data) {
        return data != null && data.length >= 12 &&
                data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F' &&
                data[8] == 'W' && data[9] == 'A' && data[10] == 'V' && data[11] == 'E';
    }

    public static boolean isPcm(byte[] data) {
        // 不一定准确，只能判断“看起来不像 WAV/MP3/FLAC 等格式”
        return data != null && !isWav(data);
    }

    /**
     * 获取 wav或pcm 的时长
     *
     * @param wavOrPcm wav或pcm数据
     */
    @SneakyThrows
    public static double getDurationSeconds(byte[] wavOrPcm) {
        AudioInputStream audioStream;
        if (isWav(wavOrPcm)) {
            audioStream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(wavOrPcm));
        } else {
            AudioFormat format = new AudioFormat(16000f, 16, 1, true, false);
            int frameSize = format.getFrameSize(); // = 2
            long frameLength = wavOrPcm.length / frameSize;
            audioStream = new AudioInputStream(new ByteArrayInputStream(wavOrPcm), format, frameLength);
        }
        try (AudioInputStream stream = audioStream) {
            AudioFormat format = stream.getFormat();
            long frames = stream.getFrameLength();
            return (frames + 0.0) / format.getFrameRate();
        }
    }

    /**
     * 移除静音 + 保留人声
     * <p>
     * 基于帧的 RMS 能量判断 + 连续人声判断
     * 只保留 人声段，尽可能过滤掉静音、环境杂音、呼吸声等非语音部分
     */
    @SneakyThrows
    public static byte[] removeSilence(byte[] audioBytes) {
        // 1. 获取音频格式
        AudioFormat format;
        if (isWav(audioBytes)) {
            try (AudioInputStream audioStream = AudioSystem.getAudioInputStream(new ByteArrayInputStream(audioBytes))) {
                format = audioStream.getFormat();
            }
        } else {
            // 默认假设是裸 PCM: 16kHz, 16bit, mono, little endian
            format = new AudioFormat(16000f, 16, 1, true, false);
        }
        int sampleRate = (int) format.getSampleRate();
        int sampleSize = format.getSampleSizeInBits() / 8; // usually 2 bytes
        boolean isBigEndian = format.isBigEndian();
        int frameSize = sampleRate / 100; // 每帧 10ms

        // 2. byte[] -> short[]
        ByteBuffer byteBuffer = ByteBuffer.wrap(audioBytes).order(isBigEndian ? ByteOrder.BIG_ENDIAN : ByteOrder.LITTLE_ENDIAN);
        ShortBuffer shortBuffer = byteBuffer.asShortBuffer();
        short[] samples = new short[shortBuffer.remaining()];
        shortBuffer.get(samples);

        // 3. 参数设置
        double threshold = 0.001;    // RMS 阈值，越大越严格
        int minVoicedFrames = 5;    // 至少连续 5 帧（50ms）才算语音段

        // 4. 分帧 + 静音判断
        List<short[]> frames = new ArrayList<>();
        for (int i = 0; i + frameSize <= samples.length; i += frameSize) {
            double sum = 0;
            for (int j = 0; j < frameSize; j++) {
                sum += samples[i + j] * samples[i + j];
            }
            double rms = Math.sqrt(sum / frameSize) / 32768.0;
            short[] frame = Arrays.copyOfRange(samples, i, i + frameSize);
            frames.add(rms > threshold ? frame : null); // 标记是否为语音帧
        }

        // 5. 保留连续语音帧段（只保留人声段）
        List<short[]> voicedFrames = new ArrayList<>();
        int count = 0;
        for (int i = 0; i < frames.size(); i++) {
            if (frames.get(i) != null) {
                count++;
            } else {
                if (count >= minVoicedFrames) {
                    for (int j = i - count; j < i; j++) {
                        voicedFrames.add(frames.get(j));
                    }
                }
                count = 0;
            }
        }
        // 处理尾部残余
        if (count >= minVoicedFrames) {
            for (int j = frames.size() - count; j < frames.size(); j++) {
                voicedFrames.add(frames.get(j));
            }
        }

        // 6. short[] -> byte[]
        ByteBuffer outputBuffer = ByteBuffer.allocate(voicedFrames.size() * frameSize * sampleSize).order(byteBuffer.order());
        for (short[] frame : voicedFrames) {
            for (short s : frame) {
                outputBuffer.putShort(s);
            }
        }
        byte[] processedBytes = outputBuffer.array();

        // 7. 封装为标准 WAV
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        try (AudioInputStream inputStream = new AudioInputStream(
                new ByteArrayInputStream(processedBytes), format,
                processedBytes.length / format.getFrameSize())) {
            AudioSystem.write(inputStream, AudioFileFormat.Type.WAVE, bos);
        }
        return bos.toByteArray();
    }
}
