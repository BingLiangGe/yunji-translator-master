package com.yunjivip.cloud.ws.gateway.test.junit;

import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.okhttp.utils.FileUtil;
import com.yunjivip.cloud.starter.provider.newtranx.NewTranxServer;
import com.yunjivip.cloud.starter.provider.newtranx.asr.NewTransAsrServer;
import com.yunjivip.cloud.ws.gateway.WsGatewayApplication;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = WsGatewayApplication.class,
        properties = {
                "spring.main.allow-bean-definition-overriding=true",
                "spring.profiles.active=test"
        }
)
public class NewTranxTest {

    @Autowired
    private NewTranxServer newTranxServer;

    @Test
    public void testTts(){
        byte[] tts = newTranxServer.tts("zh-CN", "你好。");
        FileUtil.bytes2File(tts, "/Users/tanx/Desktop/test.mp3");
    }

}
