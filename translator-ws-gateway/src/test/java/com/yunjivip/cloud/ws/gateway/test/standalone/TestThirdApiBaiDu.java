package com.yunjivip.cloud.ws.gateway.test.standalone;

import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.baidu.BaiduServer;
import com.yunjivip.cloud.starter.provider.baidu.enums.AsrFileType;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTRequest;
import com.yunjivip.cloud.starter.provider.baidu.model.BaiDuTTSRequest;
import java.io.FileNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.annotation.Description;

/**
 * @author lihai
 * @create 2021-10-21 9:25 上午
 * @desc 测试谷歌接口
 */
@Slf4j
@Description("测试第三方API-百度")
public class TestThirdApiBaiDu extends BaiduServer{

  private String token;

  @Before
  @Description("初始化")
  public void init(){
    token = this.token("https://openapi.baidu.com/oauth/2.0/token", "YVNt8PY0r5nxVPCGMTc90uB8", "uZ7B5Mj9Hg8BDCshwB6B5fRZmQCKMWXy");
  }

  @Test
  @Description("测试ASR-短语音识别")
  public void testASR() throws FileNotFoundException{
    String languageCode = "1537";
    String cuid = String.valueOf(System.currentTimeMillis());
    byte[] audio = FileUtil.file2byte("/Users/lihai/Downloads/yunji-test/metting_zh.wav");
    String result = new BaiduServer().voiceToText(
        "http://vop.baidu.com/server_api",
        token,
        String.format("baidu-asr-%s",cuid),
        languageCode,
        AsrFileType.M4A,
        audio);
    log.info("响应结果:{}",result);
  }

  @Test
  @Description("测试ATS-对话翻译")
  public void testATS()  {
  }

  @Test
  @Description("测试TTS-文本翻译")
  public void testTTS(){
    String sourceText = "小学的钟声响起了。小明没有妈妈。";
    BaiDuTTRequest request = BaiDuTTRequest.builder()
        .host("http://api.fanyi.baidu.com")
        .appId("20161125000032711")
        .securityKey("6sRkYWCUcZ9zckzhzaeu")
        .sourcesLanguageCode("zh")
        .targetLanguageCode("en")
        .text(sourceText)
        .build();
    String result = new BaiduServer().textToText(request);
    log.info("响应结果:{}",result);
  }

  @Test
  @Description("测试TTV-文本翻译成语音")
  public void testTTV() throws Exception {
    String sourceText = "我是中国人";
    BaiDuTTSRequest zh = BaiDuTTSRequest.builder()
        .host("http://tsn.baidu.com/text2audio")
        .languageCode("zh")
        .text(sourceText)
        .token(token)
        .per(1)
        .build();
    byte[] bytes = textToVoice(zh);
    FileUtil.bytes2File(PcmWavUtil.parse(bytes, 16000), "/Users/lihai/Downloads/yunji-test/testTTV.wav");
  }

  @Test
  @Description("测试SATS-同声传译")
  public void testSATS(){

  }

}
