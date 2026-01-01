//package com.yunjivip.cloud.starter.provider.newtranx.test;
//
//import com.alibaba.fastjson.JSON;
//import com.alibaba.fastjson.JSONArray;
//import com.alibaba.fastjson.JSONObject;
//import com.fasterxml.jackson.annotation.JsonValue;
//import java.util.ArrayList;
//import java.util.List;
//
///**
// * @author lihai
// * @create 2021-11-05 6:36 下午
// * @desc
// */
//public class MtDemo {
////  private String uri = "https://api.open.newtranx.com/mt-api/v1/common/en-zh/translate";
////  private String apiKey = "a535b1485db350f49df6c20d568022a1";
////  public List<String> translate0(String srcLang, String tgtLang, String sourceText, int nBest) throws Exception {
////    String rawLangPairStr = String.format("%s-%s", srcLang, tgtLang);
////    String bindUri = uri.replaceAll("__LANG_PAIR__", rawLangPairStr);
////    JsonObjectBuilder jsonBuilder = JSON.createBuilderFactory(null).createObjectBuilder();
////    jsonBuilder.add("text", sourceText);
////    String jsonStr = jsonBuilder.build().toString();
////    Request request = Request.Post(bindUri)
////        .bodyString(jsonStr, ContentType.APPLICATION_JSON);
////    if (StringUtils.isNotBlank(apiKey))
////      request.addHeader("apikey", apiKey);
////    long beginTime = System.currentTimeMillis();
////    Content content = request
////        .execute()
////        .returnContent();
////    long endTime = System.currentTimeMillis();
////    JSONObject resultJson = JSON.createReader(content.asStream()).readObject();
////    JSONArray nBestArr = resultJson.getJsonArray("translation");
////    List<String> result = new ArrayList<>(nBestArr.size());
////    for (JsonValue value : nBestArr) {
////      JSONArray segments = ((JSONObject) value).getJsonArray("translated");
////      StringBuffer sb = new StringBuffer();
////      for (JsonValue segV : segments) {
////        JSONObject seg = (JSONObject) segV;
////        sb.append(seg.getString("text"));
////      }
////      result.add(sb.toString());
////    }
////    return result;
////  }
//}
