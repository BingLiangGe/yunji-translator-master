package com.yunjivip.cloud.api.util;

import com.alibaba.fastjson.JSONObject;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;

import java.net.URL;

/**
 * @author John
 * @since 2021/9/26 14:28
 */
public class XmlParseUtil {

    public static JSONObject urlToJSON(String netUrl){
        try {
            URL url = new URL(netUrl);
            SAXReader reader = new SAXReader();
            Document document = reader.read(url);
            Element rootElement = document.getRootElement();
            Element element = rootElement.element("action");
            Element array = element.element("array");
            Element data = array.element("data");
            return JSONObject.parseObject(data.getText());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static void main(String[] args) {
        String url = "http://yunji-speech.oss-cn-shenzhen.aliyuncs.com/recording-to-text/text/372169067517181952.xml";
        JSONObject jsonObject = urlToJSON(url);
        String fromText = jsonObject.get("fromText").toString();
        Object toText = jsonObject.get("toText");
        System.out.println(toText);
        System.out.println(fromText);


    }
}

