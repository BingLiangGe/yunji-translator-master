package com.yunjivip.cloud.ws.gateway.test.iflytek;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekAsrSubscriberPool;
import com.yunjivip.cloud.ws.gateway.config.IflytekProperty;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.asr.IflytekAsrServiceImpl;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.util.Arrays;

public class Iflytek {

    private static final Logger log = LoggerFactory.getLogger(Iflytek.class);

   public static class Consumer implements BusinessConsumer {

        @Override
        public void consumer(MessageInfo messageInfo) {
            System.out.println(JSON.toJSONString(messageInfo));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        IflytekAsrSubscriberPool iflytekAsrSubscriberPool = new IflytekAsrSubscriberPool();
        IflytekProperty iflytekProperty = new IflytekProperty();
        Consumer messageConsumer = new Consumer();
        AsrContext asrContext = new AsrContext();
        iflytekProperty.setApiKey("6e8248ad9e80c8102cb509b60a521037");
        iflytekProperty.setApiSecret("YzFmYWM4MWJmOGNhZmQyMWVjOWIzYjBh");
        iflytekProperty.setAppId("7993de0a");
        iflytekProperty.setLimitSendThirdAsrStreamSize(1280);
        iflytekProperty.setLimitSendThirdAsrStreamIntervalTime(10);
        IflytekAsrServiceImpl iflytekAsrService = new IflytekAsrServiceImpl(
                iflytekAsrSubscriberPool,
                iflytekProperty,
                messageConsumer
        );
        AsrChannelSelectorVO asrChannelSelectorVO = new AsrChannelSelectorVO();
        asrChannelSelectorVO.setTranslator(TranslatorNameEnum.IFLYTEK);
        asrChannelSelectorVO.setFormat(AudioFormatEnum.PCM);
        TransLangSupportVO transLangSupportVO = new TransLangSupportVO();
        transLangSupportVO.setLangId(122);
        transLangSupportVO.setGender(1);
//        transLangSupportVO.setLanguageCode("en_us");
        transLangSupportVO.setLanguageCode("zh_cn");
        transLangSupportVO.setAsrEnabled(true);
        asrChannelSelectorVO.setFrom(transLangSupportVO);
        iflytekAsrService.startOrEnd(WsApiCodeEnum.ASR, FlagEnum.START, "1", asrChannelSelectorVO);
        String file1 = "/Users/tanx/Desktop/2.pcm";
        try (FileInputStream fs = new FileInputStream(file1)) {
            byte[] buffer = new byte[1280];
            while (true) {
                int len = fs.read(buffer);
                if (len == -1) {
                    break;
                }
                byte[] bytes = Arrays.copyOf(buffer, len);
                iflytekAsrService.doing("1", bytes);
                Thread.sleep(10);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        iflytekAsrService.startOrEnd(WsApiCodeEnum.ASR, FlagEnum.END, "1", asrChannelSelectorVO);
        Thread.sleep(1000 * 60);

    }

}
