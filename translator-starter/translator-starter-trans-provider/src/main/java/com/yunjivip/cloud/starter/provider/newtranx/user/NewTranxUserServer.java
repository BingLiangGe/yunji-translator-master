package com.yunjivip.cloud.starter.provider.newtranx.user;

import cn.hutool.http.ContentType;
import cn.hutool.http.Header;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpUtil;
import java.util.HashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.springframework.context.annotation.Description;

/**
 * @author lihai
 * @create 2021-11-03 7:01 下午
 * @desc 新译用户接口服务
 */
@Slf4j
public class NewTranxUserServer {

  /*
   * @Author face
   * @Description 发送用户注册验证码
   * @Date 2021/11/4
   **/
  @Test
  @Description("发送用户注册验证码")
  public void registerSendVCode(){
    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/registerSendVCode";
    Map<String, Object> paramMap = new HashMap();
    paramMap.put("countryCode","63");
    paramMap.put("principal","15118135523");

    String result = HttpRequest.post(url)
        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
        .body(paramMap.toString()).timeout(20000).execute().body();
    log.info("发送用户注册验证码结果:{}",result);
  }

  /*
   * @Author face
   * @Description 用户注册
   * @Date 2021/11/4
   **/
  @Test
  @Description("用户注册")
  public void register(){
    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/register";
    Map<String, Object> paramMap = new HashMap();
    paramMap.put("countryCode","");
    paramMap.put("principal","15118135523");
    paramMap.put("password","199110lh ");
    paramMap.put("countryCode","");
    paramMap.put("clientId","970200e0a4d0430399508e01f5d7620b");

    String result = HttpRequest.post(url)
        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
        .body(paramMap.toString()).timeout(20000).execute().body();
    log.info("用户注册结果:{}",result);
  }

  /*
   * @Author face
   * @Description 用户基本信息查询
   * @Date 2021/11/4
   **/
  @Test
  @Description("用户基本信息查询")
  public void getUserInfo(){
    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/getById";
    Map<String, Object> paramMap = new HashMap();
    paramMap.put("countryCode","");
    paramMap.put("principal","15118135523");
    paramMap.put("password","199110lh ");
    paramMap.put("countryCode","");
    paramMap.put("clientId","970200e0a4d0430399508e01f5d7620b");

    String result = HttpRequest.post(url)
        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
        .body(paramMap.toString()).timeout(20000).execute().body();
    log.info("用户注册结果:{}",result);

  }

  /*
   * @Author face
   * @Description 用户登录认证
   * @Date 2021/11/4
   **/
  @Test
  @Description("用户登录认证")
  public void authorize(){
    //String url = "https://passport.newtranx.com/newtranx-api/user-api/auth/authorize";
    String url = "https://accounts.newtranx.com/api/v1/oauth2/authorize";
    Map<String, Object> paramMap = new HashMap();
    paramMap.put("principal","15118135523");
    paramMap.put("password","199110lh ");
    paramMap.put("redirectUrl","https://catprotest.newtranx.com/#/home/project/list");
    paramMap.put("clientId","970200e0a4d0430399508e01f5d7620b");

    String result = HttpRequest.post(url)
        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
        .body(paramMap.toString()).timeout(20000).execute().body();
    log.info("用户登录认证结果:{}",result);
  }

  /*
   * @Author face
   * @Description 用户获取Toke
   * @Date 2021/11/4
   **/
  @Test
  @Description("用户获取Token")
  public void authorizeToken(){
    //String url = "https://passport.newtranx.com/newtranx-api/user-api/auth/authorizeToken";
    String url = "https://accounts.newtranx.com/api/v1/oauth2/token";
    Map<String, Object> paramMap = new HashMap();
    paramMap.put("grantType","AUTHORIZATION_CODE ");
    paramMap.put("redirectUrl","https://catprotest.newtranx.com/#/home/project/list");
    paramMap.put("clientId","970200e0a4d0430399508e01f5d7620b");

    String result= HttpUtil.get(url, paramMap);
    log.info("用户获取Token结果:{}",result);
  }

}
