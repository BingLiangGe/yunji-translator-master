//package com.yunjivip.cloud.starter.provider.newtranx.test;
//
//import com.yunjivip.cloud.starter.provider.newtranx.base.ErrorType;
//import com.yunjivip.cloud.starter.provider.newtranx.base.FacadeUtils;
//import com.yunjivip.cloud.starter.provider.newtranx.base.FileWaveStream;
//import com.yunjivip.cloud.starter.provider.newtranx.comment.IndexRestServiceTester;
//import com.yunjivip.cloud.starter.provider.newtranx.comment.MeetingRestServiceTester;
//import com.yunjivip.cloud.starter.provider.newtranx.comment.Voucher;
//import com.yunjivip.cloud.starter.provider.newtranx.dto.Meeting;
//import com.yunjivip.cloud.starter.provider.newtranx.dto.MeetingCreateVo;
//import java.io.IOException;
//import org.springframework.core.io.ClassPathResource;
//
///**
// * ${DESCRIPTION}
// *
// * @author wangweibin
// * @create 2019-04-08 6:19 PM
// **/
//public class ClientMian {
//
////    public static void main(String[] args) throws IOException {
////        //创建会议相关服务
////        MeetingRestServiceTester meetingRestService = FacadeUtils.getFacade("http://localhost:7001", MeetingRestServiceTester.class);
////        //创建用户系统相关服务
////        IndexRestServiceTester indexRestService = FacadeUtils.getFacade("http://localhost:7001", IndexRestServiceTester.class);
////
//////        ar-eg: 阿拉伯语 (埃及)//        de-de: 德语 (德国)
//////        en-us: 英语 (美国)
//////        es-es: 西班牙语 (西班牙)
//////        fr-fr: 法语 (法国)
//////        it-it: 意大利语 (意大利)
//////        ja-jp: 日语 (日本)
//////        pt-br: 葡萄牙语 (巴西)
//////        ru-ru: 俄语 (俄罗斯)
//////        zh-cn: 中文 (中国)
//////        ug-ug: 维语 (维吾尔)
////
////        // String accessToken = indexRestService.accessAnonymousToken(new VoucherAnonymous("tom")).getData();
////        //获取该用户的accessToken
////        String accessToken = FacadeUtils.get(indexRestService.accessToken(new Voucher("18611707013", "tim123")));
////
////        if (accessToken == null) throw ErrorType.UNAUTHORIZED("登录失败");
////        //创建会议
////        Meeting meeting = FacadeUtils.get(
////                meetingRestService.createMeeting(accessToken, new MeetingCreateVo(" Test测试会议", new String[]{"zh-cn", "en-us"}, null, null, null))
////        );
////        //获取新创建的会议code（唯一编码）
////        String code = meeting.getCode();
////        String userName = "tom4";
////        //连接会议系统实时语音识别引擎
////        MeetingASRClient client = new MeetingASRClient();
////        client.setUrl("ws://localhost:7001/socket/?code=" + code + "&userName=" + userName + "&userAgent=h5'&access_token=" + accessToken);
////        client.connect();
////
////        // 切换主讲语种
////        //meetingRestService.toggleMeetingLanguage(accessToken, code, "zh-cn");
////
////        FileWaveStream waveStream = FileWaveStream
////                .of(new ClassPathResource("audio/中文新闻联播.wav").getFile());
////
////        waveStream.stream(client::writeAndFlush);
////
////        // 销毁
////        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
////            meetingRestService.closeMeeting(accessToken, code);
////        }));
////    }
//}
