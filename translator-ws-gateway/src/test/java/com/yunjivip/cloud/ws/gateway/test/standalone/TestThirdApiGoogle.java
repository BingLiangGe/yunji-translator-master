package com.yunjivip.cloud.ws.gateway.test.standalone;

import com.google.cloud.texttospeech.v1.SsmlVoiceGender;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
import com.yunjivip.cloud.starter.provider.google.GoogleServer;
import com.yunjivip.cloud.starter.provider.google.model.GoogleTTRequest;
import java.io.FileNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.context.annotation.Description;

/**
 * @author lihai
 * @create 2021-10-21 9:25 上午
 * @desc 测试谷歌接口
 */
@Slf4j
@Description("测试第三方API-谷歌")
public class TestThirdApiGoogle extends GoogleServer {

  @Test
  @Description("测试ASR-短语音识别")
  public void testASR() throws FileNotFoundException {
    byte[] bytes = FileUtil.file2byte("/Users/lihai/Downloads/yunji-test/monitor_zh.ogg");
    String result = voiceToTextEncode("zh", bytes);
    log.info("测试结果:{}",result);
  }

  @Test
  @Description("测试ATS-对话翻译")
  public void testATS() throws FileNotFoundException {
    String languageCode = "";
    byte[] audio = FileUtil.file2byte("/Users/lihai/Downloads/yunji-test/metting_zh.wav");
    String result = new GoogleServer().voiceToText(languageCode, audio, AudioFormatEnum.WAV);
    log.info("测试结果:{}",result);
  }

  @Test
  @Description("测试TTS-文本翻译")
  public void testTTS(){
    String languageCode = "km";
    String sourceText = "小学的钟声响起了。小明没有妈妈。";
    GoogleTTRequest googleTTRequest = GoogleTTRequest.builder()
        .text(sourceText)
        .targetLanguageCode(languageCode)
        .host("https://translation.googleapis.com")
        .key("AIzaSyAMavBBYxGifiaop-K4-_hd9y_WskY9FrY")
        .build();
    String result = new GoogleServer().textToText(googleTTRequest);
    log.info("测试结果:{}",result);
  }

//  @Test
//  @Description("测试TTV-文本翻译成语音")
//  public void testTTV() throws Exception {
//    String sourceText = "សំឡេងជួងសាលាបឋមសិក្សាបានបន្លឺឡើង។ Xiao Ming មិនមានម្តាយទេ។";
//    String path = "D:/test/google-tts-km.wav";
//    byte[] bytes = textToVoice(sourceText,"km-kh", SsmlVoiceGender.FEMALE);
//    FileUtil.bytes2File(PcmWavUtil.parse(bytes,24000), path);
//  }

  @Test
  @Description("测试SATS-同声传译")
  public void testSATS(){

  }
}
