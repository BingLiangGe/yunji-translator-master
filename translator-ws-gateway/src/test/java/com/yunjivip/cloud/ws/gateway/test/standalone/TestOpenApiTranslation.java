package com.yunjivip.cloud.ws.gateway.test.standalone;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.core.utils.AesUtil;
import com.yunjivip.cloud.core.utils.MD5Utils;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.ws.gateway.test.standalone.factories.WebSocketListenerFactory;
import com.yunjivip.cloud.ws.gateway.test.standalone.model.AsrRequestModel;
import com.yunjivip.cloud.ws.gateway.test.standalone.repository.AsrRepository;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.junit.Before;
import org.junit.Test;
import org.springframework.context.annotation.Description;

/**
 * @author lihai
 * @create 2021-10-21 9:25 上午
 * @desc 测试语音翻译接口
 */
@Slf4j
@Description("测试开放开发API-云集")
public class TestOpenApiTranslation {

  public WebSocket webSocket;
  private static final String url = "ws://test.translation.yunjivip.cn/ws";
  private static final String teseFile1 = "/Users/lihai/Downloads/cloud-test/968198204.ogg";
  private static final String token = "eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MzU0MTI1OTksImFwcEJpeklkIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.h-ni6xt0w0S4wEMiFeECS182sbDu2RxuM0wnsObRKdM";


  private static final String token_url = "http://test.translation.yunjivip.cn/api/ws/token";
  //用户id
  private static final String vspBizId = "327166716511518720";
  //app业务id
  private static final String appBizId = "uFJmuapSpebs1bfreuSy9UhepGzULrfs";
  //aes秘钥
  private static final String appKey = "QfdXkTqvbyofCOLe";
  //aes偏移量
  private static final String appSecretKey = "MyUQ1ytjsc9Pzb8p";


  @Before
  @Description("初始化")
  public void init(){
    WebSocketListener webSocketListener = WebSocketListenerFactory.getInstance();
    webSocket = OkUtil.instance(url).header("token",token).method(HttpMethod.WS).initWs(webSocketListener);
  }

  @Test
  @Description("测试ASR-短语音识别")
  public void testASR()throws Exception{
    AsrRequestModel model = AsrRepository.getTestAsrRepository();
    webSocket.send(JSONObject.toJSONString(model));

    Path path = Paths.get(teseFile1);
    byte[] audioBytes = Files.readAllBytes(path);
    int filePos = 0;
    while (filePos < audioBytes.length) {
      int copyLength = Math.min(audioBytes.length - filePos, 100);
      byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
      filePos += copyLength;
      webSocket.send(ByteString.of(ByteBuffer.wrap(audio)));
      Thread.sleep(10);
    }
    model.setFlag("end");
    String reqData = JSONObject.toJSONString(model);
    webSocket.send(reqData);
    log.info("发送结束:{}",reqData);
  }

  @Test
  @Description("测试ATS-对话翻译")
  public void testATS(){

  }

  @Test
  @Description("测试TTS-语音合成")
  public void testTTS(){

  }

  @Test
  @Description("测试SATS-同声传译")
  public void testSATS(){

  }

  @Test
  @Description("测试获取token")
  public void testGenderToken(){
    long time = System.currentTimeMillis();
    String md5 = MD5Utils.MD5Encode(String.format("%s-%d", vspBizId, time));
    JSONObject reqData = new JSONObject();
    reqData.put("sign",md5);
    reqData.put("time", time);
    String dataStr = AesUtil.encryptCbcMode(reqData.toJSONString(), appKey, appSecretKey);
    log.info("获取token入参:{}",dataStr);
    String result = OkUtil.instance(token_url)
        .method(HttpMethod.POST)
        .params("appBizId", appBizId)
        .params("dataStr", dataStr)
        .jsonPost()
        .execute();
    log.info("获取token结果:{}",result);
    JSONObject resultData = JSON.parseObject(result);
    System.out.println(resultData.getJSONObject("data").getString("token"));
  }
}
