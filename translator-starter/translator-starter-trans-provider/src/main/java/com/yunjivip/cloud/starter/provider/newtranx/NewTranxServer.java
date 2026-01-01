package com.yunjivip.cloud.starter.provider.newtranx;

import cn.hutool.core.text.UnicodeUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalCause;
import com.yunjivip.cloud.core.annotation.TakeTimeLog;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.AudioRateEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.wsgateway.NettyReceiveListener;
import com.yunjivip.cloud.core.utils.AudioConvertUtil;
import com.yunjivip.cloud.starter.provider.newtranx.base.FileWaveStream;
import com.yunjivip.cloud.starter.provider.newtranx.client.MeetingASRClient;
import com.yunjivip.cloud.starter.provider.newtranx.entity.NewTranxRequest;
import com.yunjivip.cloud.starter.provider.newtranx.entity.Param;
import com.yunjivip.cloud.starter.provider.niu.ProviderTtResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.io.FileUtils;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import javax.validation.constraints.NotNull;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

/**
 * @author lihai
 * @create 2021-11-03 7:00 下午
 * @desc 新译语音服务
 */
@Component
@Slf4j
@Description("三方接口-新译语音服务")
public class NewTranxServer {

  private NettyReceiveListener nettyReceiveListener;

  private final String apiKey = "a535b1485db350f49df6c20d568022a1";
  private String ttsUrl = "https://api.open.newtranx.com/v1/synthesis";
  private String ttUrl = "https://api.open.newtranx.com/mt-api/v1/common/%s/translate";
  private String asrUrl = "wss://api.open.newtranx.com/asr-api/v3/recognize?from=";

  //短语音识别
  private String sasrUrl = "http://221.122.93.198:8120/audio/identification/%s";

  //新的文本翻译接口
  private final String newTtUrl = "https://api.newtranx.com/newtranx-api/open/textTranslate";

  private final LoadingCache<String, MeetingASRClient> clientConnectPool =
          // CacheBuilder的构造函数是私有的，只能通过其静态方法newBuilder()来获得CacheBuilder的实例
          CacheBuilder.newBuilder()
                  // 设置缓存容器的初始容量为10
                  .initialCapacity(10)
                  // 设置缓存最大容量为MAX_VALUE，超过之后就会按照LRU最近虽少使用算法来移除缓存项
                  .maximumSize(Integer.MAX_VALUE)
                  // 设置并发级别为4，并发级别是指可以同时写缓存的线程数
                  .concurrencyLevel(4)
          //设置时间对象没有被读/写访问则对象从内存中删除(在另外的线程里面不定期维护)/访问1分钟后失效
          .expireAfterAccess(5, TimeUnit.MINUTES)
          // 设置写缓存后2分钟
          .expireAfterWrite(5, TimeUnit.MINUTES)
          // 设置缓存的移除通知
          .removalListener(notification -> {
            String cacheKey = (String) notification.getKey();
            RemovalCause removalCause = notification.getCause();
            log.info("连接池缓存移除:{},移除原因:{}", cacheKey, JSON.toJSONString(removalCause));
            MeetingASRClient client = (MeetingASRClient) notification.getValue();
            byte[] bytes = "EOF".getBytes(StandardCharsets.UTF_8);
            client.writeAndFlush(bytes);
            client.close();
          })
          .build(new CacheLoader<String, MeetingASRClient>() {
            @Override
            public MeetingASRClient load(String sessionId) {
              String sessionFrom = sessionId.split("_")[0];
              MeetingASRClient client = new MeetingASRClient(apiKey,sessionFrom,asrUrl.concat(sessionFrom));
              client.connect();
              log.info("现有连接池个数：{},创建一个新连接池:{}", clientConnectPool.size(), sessionId);
              return client;
            }
          });


  /**
   * @Author face
   * @Description 连接池, 使用loadingCache构建本地缓存，利用LRU过期时间自动淘汰共享连接，淘汰连接时释放资源
   * @Date 2021/11/8
   **/
  @Description("获取新译语音服务连接池")
  public MeetingASRClient getConnectPool(@NotNull String sessionId, @NotNull String from) {
    try {
      String poolKey = this.getCacheKey(sessionId, from);
      MeetingASRClient client = clientConnectPool.get(poolKey);
      return client;
    } catch (ExecutionException e) {
      log.error("获取新译语音服务连接池异常,{}",sessionId, e);
      return null;
    }
  }

  @TakeTimeLog("TT文本翻译接口")
  public ProviderTtResponse tt(@NotNull String from, @NotNull String text) throws SocketTimeoutException {
    try {
      String ttUrl="https://api.open.newtranx.com/mt-api/v1/common/%s/translate";
      ttUrl = String.format(ttUrl, from);
      com.alibaba.fastjson.JSONObject paramMap = new com.alibaba.fastjson.JSONObject();
      paramMap.put("text", text);
      log.info("新译机器翻译入参:{},{}", ttUrl, paramMap);
      String result = HttpRequest.post(String.format(ttUrl, from))
          .header("content-type", "application/json")
          .header("apikey", apiKey)
          .header("cache-control", "no-cache")
          .header("postman-token", apiKey)
          .body(paramMap.toJSONString()).timeout(20000).execute()
          .body();
      String res = UnicodeUtil.toString(result);

      com.alibaba.fastjson.JSONObject resObj = com.alibaba.fastjson.JSONObject.parseObject(res);
      JSONArray resultArray = resObj.getJSONArray("translation").getJSONObject(0).getJSONArray("translated");
      StringBuilder sb=new StringBuilder("");
      for (int i = 0; i < resultArray.size(); i++) {
        sb.append(resultArray.getJSONObject(i).getString("text"));
      }

      log.info("新译机器翻译结果:{}", sb.toString());
      return ProviderTtResponse.success(sb.toString());
    } catch (Exception e) {
      log.error("TT文本翻译接口异常", e);
      return ProviderTtResponse.fail("TT文本翻译接口异常");
    }
  }

  public ProviderTtResponse newTt(String from, String text) {

    return null;
  }

  @TakeTimeLog("TTS文本翻译成语音接口")
  public byte[] tts(@NotNull String from, @NotNull String text) {
    try {
      NewTranxRequest config = new NewTranxRequest();
      config.setEncoding("MP3");
      config.setLanguage(from);
      config.setSample_rate("16000");

      HttpRequest mRequest = new HttpRequest(ttsUrl).header("apiKey", apiKey);
      mRequest.setMethod(Method.POST);
      Param param1 = new Param();
      param1.setConfig(config);
      param1.setText(text);
      JSONObject jsonObject = JSONUtil.parseObj(param1);
      mRequest.body(jsonObject.toString());
      log.info("新译tts接口执行开始:{},{}", ttsUrl,jsonObject);
      HttpResponse mResponse = mRequest.execute();
      log.info("新译tts接口执行结果:{}",mResponse.isOk());
      if (mResponse.isOk()) {
        byte[] result = mResponse.bodyBytes();
        return result;
      } else {
        log.error("TTS文本翻译成语音接口失败,{}",JSON.toJSONString(mResponse));
      }
    } catch (Exception e) {
      log.error("TTS文本翻译成语音接口异常", e);
    }
    return null;
  }

  @TakeTimeLog("ASR新译语音输入流接口")
  public void asrDoing(@NotNull String sessionId, @NotNull String form, @NotNull byte[] bytes,NettyReceiveListener nettyReceiveListener) {
    try {
      String poolKey = this.getCacheKey(sessionId, form);
      MeetingASRClient client = clientConnectPool.get(poolKey);
      client.setNettyReceiveListener(nettyReceiveListener);
      log.info("ASR新译语音输入流接口发送字节:{},{},{}",sessionId,form,bytes.length);
      InputStream input = new ByteArrayInputStream(bytes);
      FileWaveStream.stream(client::writeAndFlush,input);
      byte[] endBytes = "EOF".getBytes(StandardCharsets.UTF_8);
      client.writeAndFlush(endBytes);
    } catch (Exception e) {
      log.error("ASR新译语音输入流接口异常", e);
    }
  }

  /**
   * 新译短语音识别
   * @param sessionId
   * @param form
   * @param bytes
   * @return
   */
  public String asr(String sessionId,String form,byte[] bytes) throws IOException {
    if(bytes.length==0){
      throw new BusinessException(ResponseStatus.ASR_NOT_FOUND);
    }
    long filename = System.currentTimeMillis();
    File file=new File(filename+".wav");
    FileUtils.writeByteArrayToFile(file,bytes);
    String url=String.format(sasrUrl,form);
    com.alibaba.fastjson.JSONObject json=new com.alibaba.fastjson.JSONObject();
    json.put("file",file);
    OkHttpClient client=new OkHttpClient.Builder()
            .connectTimeout(10,TimeUnit.SECONDS)
            .writeTimeout(10,TimeUnit.SECONDS)
            .readTimeout(10,TimeUnit.SECONDS)
            .build();
    RequestBody requestBody=new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file",file.getName(),RequestBody.create(MediaType.parse("multipart/form-data"),file))
            .build();
    Request request=new Request.Builder()
            .url(url)
            .post(requestBody)
            .build();
    long start=System.currentTimeMillis();
    Response execute = client.newCall(request).execute();
    long end=System.currentTimeMillis();
    String result=execute.body().string();
    log.info("新译短语音识别共计耗时：{}/ms, 响应：{}",(end-start),result);
    return result;
  }

  @TakeTimeLog("ASR新译语音识别关闭接口")
  public void asrClose(@NotNull String sessionId, @NotNull String from) {
    try {
      String poolKey = this.getCacheKey(sessionId, from);
      clientConnectPool.invalidate(poolKey);
    } catch (Exception e) {
      log.error("ASR新译语音识别关闭接口异常", e);
    }
  }

  @SneakyThrows
  @TakeTimeLog("ASR新译短语音识别")
  public static void main(String[] args){
    String sasrUrl="http://221.122.93.198:8120/audio/identification/zh-CN";
    Path path = Paths.get("D:/test/testOgg.ogg");
    byte[] bytes = Files.readAllBytes(path);
    bytes = AudioConvertUtil.INSTANCE.formatConvert(bytes, AudioFormatEnum.OPUS_OGG, AudioFormatEnum.WAV, AudioRateEnum.RATE_16000);
    long filename = System.currentTimeMillis();
    File file=new File(filename+".wav");
    FileUtils.writeByteArrayToFile(file,bytes);

    com.alibaba.fastjson.JSONObject json=new com.alibaba.fastjson.JSONObject();
    json.put("file",file);
    OkHttpClient client=new OkHttpClient.Builder()
            .connectTimeout(10,TimeUnit.SECONDS)
            .writeTimeout(10,TimeUnit.SECONDS)
            .readTimeout(10,TimeUnit.SECONDS)
            .build();
    RequestBody requestBody=new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file",file.getName(),RequestBody.create(MediaType.parse("multipart/form-data"),file))
            .build();
    Request request=new Request.Builder()
            .url(sasrUrl)
            .post(requestBody)
            .build();
    long start=System.currentTimeMillis();
    Response execute = client.newCall(request).execute();
    long end=System.currentTimeMillis();
    String result = execute.body().string();
    System.out.println(result);
    System.out.println(String.format("耗时：%s/ms",(end-start)));
  }

  /**
   * @Author face
   * @Description 获取唯一key
   * @Date 2021/11/8
   **/
  private String getCacheKey(@NotNull String sessionId, @NotNull String from) {
    return from.concat("_").concat(sessionId);
  }

  public NettyReceiveListener getNettyReceiveListener() {
    return nettyReceiveListener;
  }

  public void setNettyReceiveListener(NettyReceiveListener nettyReceiveListener) {
    this.nettyReceiveListener = nettyReceiveListener;
  }


}
