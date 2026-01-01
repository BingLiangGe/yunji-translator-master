//package com.yunjivip.cloud.starter.provider.newtranx.test;
//
//import com.yunjivip.cloud.core.enums.AudioFormatEnum;
//import com.yunjivip.cloud.core.enums.AudioRateEnum;
//import com.yunjivip.cloud.core.utils.AudioConvertUtil;
//import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
//import com.yunjivip.cloud.starter.provider.newtranx.base.FileWaveStream;
//import com.yunjivip.cloud.starter.provider.newtranx.client.MeetingASRClient;
//import java.io.ByteArrayInputStream;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.nio.charset.StandardCharsets;
//import javax.validation.constraints.NotNull;
//import org.springframework.core.io.ClassPathResource;
//
///**
// * ${DESCRIPTION}
// **/
//public class ClientMian1 {
//
//    public static void main(String[] args) throws IOException, InterruptedException {
//        String apiKey = "a535b1485db350f49df6c20d568022a1";
//        String language = "zh-CN";
//        String url = "wss://api.open.newtranx.com/asr-api/v3/recognize?from=zh-CN";
//        MeetingASRClient client = new MeetingASRClient(apiKey,language,url);
//        client.connect();
//        File file = new File("/Users/lihai/Downloads/yunji-test/monitor_zh.ogg");
//        //FileWaveStream waveStream = FileWaveStream.of(file);
//        //waveStream.stream(client::writeAndFlush);
//
//        FileInputStream fileInputStream = new FileInputStream(file);
//        byte[] bytes = FileUtil.input2byte(fileInputStream);
//        System.err.println("转化前字节数:"+bytes.length);
//        bytes = AudioConvertUtil.INSTANCE.formatConvert(bytes, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.WAV, AudioRateEnum.RATE_16000);
//        System.err.println("转化后字节数:"+bytes.length);
//
//        InputStream input = new ByteArrayInputStream(bytes);
//        byte[] buffer = new byte[2730];
//        int counter = 0;
//        int total = 0;
//        while ((counter = input.read(buffer, 0, buffer.length)) != -1) {
//            if (counter > 0) {
//                total = total+buffer.length;
//                //System.out.println("当前读取已经发送总字节："+total+",当前循环发送单次字节:"+buffer.length);
//                client.writeAndFlush(buffer);
//                //byte[] byteEnd = "EOF".getBytes(StandardCharsets.UTF_8);
//               // client.writeAndFlush(byteEnd);
//                //System.out.println("当前已经发送结束指令："+total+",当前发送单次结束指令字节:"+byteEnd.length);
//                Thread.sleep(200);
//            }
//        }
//    }
//}
