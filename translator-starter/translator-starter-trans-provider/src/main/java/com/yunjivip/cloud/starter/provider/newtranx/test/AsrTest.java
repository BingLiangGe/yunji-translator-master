//package com.yunjivip.cloud.starter.provider.newtranx.test;
//
//import com.yunjivip.cloud.core.annotation.TakeTimeLog;
//import com.yunjivip.cloud.core.model.wsgateway.NettyReceiveListener;
//import com.yunjivip.cloud.starter.provider.newtranx.AsrServer;
//import io.netty.channel.Channel;
//import io.netty.handler.codec.http.websocketx.TextWebSocketFrame;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Test;
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.math.BigDecimal;
//import java.nio.charset.StandardCharsets;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.Paths;
//import java.text.DecimalFormat;
//
///**
// * @author John
// * @description TODO
// * @since 2022-06-01  15:50
// */
//@Slf4j
//public class AsrTest {
//
//    @Autowired
//    AsrServer asrServer;
//
//    @Test
//    @TakeTimeLog("ASR语音识别接口测试")
//    public void asr() throws Exception {
//        //语言编码，支持 `ar-EG(阿拉伯语)`, `da-DK(丹麦语)`, `de-DE(德语)`, `en-US(英语)`, `es-ES(西班牙语)`, `fi-FI`(芬兰语),
//        // `fr-FR`(法语), `it-IT(意大利语)`, `ja-JP(日语)`, `ko-KR`(韩语), `nb-NO`(挪威语), `nl-NL`(荷兰语), `pl-PL`(波兰语),
//        // `pt-BR(巴西葡萄牙语)`, `pt-PT(葡萄牙语)`, `ru-RU(俄语)`, `zh-CN(中文,普通话,简体)`, `zh-HK(粤语)`, `th-TH`(泰语)
//        String from = "zh-CN";
//        String sid = "12345678904";
//        AsrServer asrServer = new AsrServer();
////        NettyReceiveListener nettyReceiveListener = new NettyReceiveListener() {
////            @Override
////            public void receive(Channel channel, TextWebSocketFrame frame) {
////                log.info("接收新译响应消息：{}",frame.text());
////            }
////        };
//        Path path = Paths.get("D:/test/1小时.pcm");
//        byte[] bytes = Files.readAllBytes(path);
//        asrServer.asrDoing(sid,from,bytes);
//    }
//
//
//    /**
//     * 将文件大小由Byte转为MB或者KB
//     * @return
//     */
//    private static String fileSizeByteToM(Long size) {
//
//        BigDecimal fileSize = new BigDecimal(size);
//        BigDecimal param = new BigDecimal(1024);
//        int count = 0;
//        while(fileSize.compareTo(param) > 0 && count < 5)
//        {
//            fileSize = fileSize.divide(param);
//            count++;
//        }
//        DecimalFormat df = new DecimalFormat("#.##");
//        String result = df.format(fileSize) + "";
//        switch (count) {
//            case 0:
//                result += "B";
//                break;
//            case 1:
//                result += "KB";
//                break;
//            case 2:
//                result += "MB";
//                break;
//            case 3:
//                result += "GB";
//                break;
//            case 4:
//                result += "TB";
//                break;
//            case 5:
//                result += "PB";
//                break;
//        }
//        return result;
//    }
//}
