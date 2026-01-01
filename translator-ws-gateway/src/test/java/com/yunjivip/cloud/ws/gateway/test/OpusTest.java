//package com.yunjivip.cloud.ws.gateway.test;
//
//import cn.hutool.core.io.FileUtil;
//import com.yunjivip.cloud.core.utils.PcmWavUtil;
//import com.yunjivip.cloud.ws.gateway.codec.opus.OpusConstants;
//import com.yunjivip.cloud.ws.gateway.codec.opus.OpusDecoder;
//import com.yunjivip.cloud.ws.gateway.codec.opus.OpusEncoder;
//import io.netty.buffer.ByteBuf;
//import io.netty.buffer.PooledByteBufAllocator;
//import lombok.SneakyThrows;
//
//public class OpusTest {
//
//    /**
//     *  ffmpeg -i 密室逃脱.wav -ar 16000 -ac 1 -f s16le -blocksize 320 密室逃脱.pcm
//     */
//    @SneakyThrows
//    public static void main(String[] args) {
//        int application = OpusConstants.OPUS_APPLICATION_VOIP;
//        int channels = OpusConstants.CHANNELS_1;
//        int sampleRate = OpusConstants.K16;
//        int frameSize = 320;
//
//        String pcmFile = "/Users/mike/Downloads/audio/密室逃脱.pcm";
//        String opusFile = "/Users/mike/Downloads/audio/密室逃脱.opus";
//        String decodePcmFile = "/Users/mike/Downloads/audio/密室逃脱2.wav";
//
//        OpusEncoder opusEncoder = OpusEncoder.create(sampleRate, frameSize, channels, application);
//        byte[] opusData = opusEncoder.encode(FileUtil.readBytes(pcmFile));
//        FileUtil.writeBytes(opusData, opusFile);
//        opusEncoder.close();
//
//        System.out.println("================== 编码成功 ========================");
//
//        byte[] bytes = FileUtil.readBytes(opusFile);
//        ByteBuf byteBuf = PooledByteBufAllocator.DEFAULT.directBuffer(bytes.length).writeBytes(bytes);
//        byte[] pcmData = OpusDecoder.decode(byteBuf);
//        byte[] wavData = PcmWavUtil.parse(pcmData, sampleRate);
//        FileUtil.writeBytes(wavData, decodePcmFile);
//
//        System.out.println("================== 解码成功 ========================");
//    }
//}
