//package com.yunjivip.cloud.starter.provider.newtranx.test;
//
//import cn.hutool.http.ContentType;
//import cn.hutool.http.Header;
//import cn.hutool.http.HttpRequest;
//import cn.hutool.http.HttpUtil;
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONObject;
//import com.yunjivip.cloud.aspect.TakeTimeAspect;
//import com.yunjivip.cloud.core.annotation.TakeTimeLog;
//import java.util.HashMap;
//import java.util.Map;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.Test;
//import org.springframework.context.annotation.Description;
//
///**
// * @author lihai
// * @create 2021-11-03 7:01 下午
// * @desc 新译用户接口服务
// */
//@Slf4j
//public class NewTranxUserServerTest extends TakeTimeAspect {
//
//  /*
//   * @Author face
//   * @Description 发送用户注册验证码
//   * @Date 2021/11/4
//   **/
//  @Test
//  @TakeTimeLog("发送用户注册验证码")
//  public void registerSendVCode(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/registerSendVCode";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("countryCode","86");
//    paramMap.put("principal","15118135523");
//
//    log.info("发送用户注册验证码入参:{}", paramMap.toJSONString());
//    String result = HttpRequest.post(url)
//        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
//        .body(paramMap.toJSONString()).timeout(20000).execute().body();
//    log.info("发送用户注册验证码结果:{}",result);
//  }
//
//  /*
//   * @Author face
//   * @Description 用户注册
//   * @Date 2021/11/4
//   * {"success":true,"resultCode":"200","resultMessage":"成功","data":{"id":"1456093136357953537","userName":null,"countryCode":"86","userMobile":"15118135523","userEmail":null,"userAvatar":null,"realName":null,"registerClient":"1635994321378"}}
//   **/
//  @Test
//  @TakeTimeLog("用户注册")
//  public void register(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/register";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("countryCode","86");
//    paramMap.put("principal","15118135523");
//    paramMap.put("password","123456");
//    paramMap.put("vcode","325746");
//    paramMap.put("clientId",1635994321378L);
//    log.info("用户注册入参:{}", paramMap.toJSONString());
//    String result = HttpRequest.post(url)
//        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
//        .body(paramMap.toJSONString()).timeout(20000).execute().body();
//    log.info("用户注册结果:{}",result);
//  }
//
//  /*
//   * @Author face
//   * @Description 用户基本信息查询
//   * @Date 2021/11/4
//   **/
//  @Test
//  @TakeTimeLog("用户基本信息查询")
//  public void getUserInfo(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/getById";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("userId","1456093136357953537");
//    String result= HttpUtil.get(url, paramMap);
//    log.info("用户基本信息查询结果:{}",result);
//
//  }
//
//  /*
//   * @Author face
//   * @Description 用户登录认证
//   * @Date 2021/11/4
//   **/
//  @Test
//  @TakeTimeLog("用户登录认证")
//  public void authorize(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/auth/authorize";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("principal","15118135523");
//    paramMap.put("password","123456");
//    paramMap.put("redirectUrl","https://www.baidu.com");
//    paramMap.put("clientId","1635994321378");
//    log.info("用户登录认证入参:{}", paramMap.toJSONString());
//    String result = HttpRequest.post(url)
//        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
//        .body(paramMap.toJSONString()).timeout(20000).execute().body();
//    log.info("用户登录认证结果:{}",result);
//  }
//
//  /*
//   * @Author face
//   * @Description 用户获取Toke
//   * @Date 2021/11/4
//   **/
//  @Test
//  @TakeTimeLog("用户获取Token")
//  public void authorizeToken(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/auth/authorizeToken";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("grantType","AUTHORIZATION_CODE");
//    paramMap.put("redirectUrl","https://catprotest.newtranx.com/#/home/project/list");
//    paramMap.put("clientId","1635994321378");
//    log.info("用户获取Token入参:{}", paramMap.toJSONString());
//    String result= HttpUtil.get(url, paramMap);
//    log.info("用户获取Token结果:{}",result);
//  }
//
//  /*
//   * @Author face
//   * @Description 用户重置密码
//   * @Date 2021/11/4
//   **/
//  @Test
//  @TakeTimeLog("用户重置密码")
//  public void resetPassword(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/resetPassword";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("countryCode","86");
//    paramMap.put("principal","15118135523");
//    paramMap.put("password","123456");
//    paramMap.put("vcode","329114");
//
//    log.info("用户重置密码入参:{}", paramMap.toJSONString());
//    String result = HttpRequest.post(url)
//        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
//        .body(paramMap.toJSONString()).timeout(20000).execute().body();
//    log.info("用户重置密码结果:{}",result);
//  }
//
//  /*
//   * @Author face
//   * @Description 忘记密码，发送验证码
//   * @Date 2021/11/4
//   **/
//  @Test
//  @Description("忘记密码，发送验证码")
//  public void sendVcode(){
//    String url = "https://passport.newtranx.com/newtranx-api/user-api/user/forgetPassword/sendVcode";
//    JSONObject paramMap = new JSONObject();
//    paramMap.put("countryCode","86");
//    paramMap.put("principal","15118135523");
//
//    log.info("发送验证码入参:{}", paramMap.toJSONString());
//    String result = HttpRequest.post(url)
//        .header(Header.CONTENT_TYPE, ContentType.JSON.getValue())
//        .body(paramMap.toJSONString()).timeout(20000).execute().body();
//    log.info("发送验证码结果:{}",result);
//  }
//}
