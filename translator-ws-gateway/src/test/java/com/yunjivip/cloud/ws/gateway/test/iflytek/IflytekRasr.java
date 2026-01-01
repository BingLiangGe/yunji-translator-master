package com.yunjivip.cloud.ws.gateway.test.iflytek;

import com.alibaba.fastjson.JSON;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.FlagEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.wsgateway.MessageInfo;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.provider.callback.BusinessConsumer;
import com.yunjivip.cloud.starter.provider.iflytek.IflytekRtsrSubscriberPool;
import com.yunjivip.cloud.ws.gateway.components.cache.VTCache;
import com.yunjivip.cloud.ws.gateway.config.IflytekProperty;
import com.yunjivip.cloud.ws.gateway.config.IflytekRtsrProperty;
import com.yunjivip.cloud.ws.gateway.model.selector.AsrChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.model.selector.VtChannelSelectorVO;
import com.yunjivip.cloud.ws.gateway.outreach.vt.IflytekVtServiceImpl;
import com.yunjivip.cloud.ws.gateway.outreach.asr.base.AsrContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.util.Arrays;

public class IflytekRasr {

    private static final Logger log = LoggerFactory.getLogger(IflytekRasr.class);

   public static class Consumer implements BusinessConsumer {

        @Override
        public void consumer(MessageInfo messageInfo) {
            System.out.println(JSON.toJSONString(messageInfo));
        }
    }

    public static void main(String[] args) throws InterruptedException {
        IflytekRtsrSubscriberPool iflytekRtsrSubscriberPool = new IflytekRtsrSubscriberPool();
        IflytekRtsrProperty iflytekProperty = new IflytekRtsrProperty();
        Consumer messageConsumer = new Consumer();
        iflytekProperty.setApiKey("ef94a2889ba5e17ec5f5306589faf064");
        iflytekProperty.setAppId("7993de0a");
        iflytekProperty.setLimitSendThirdAsrStreamSize(1280);
        iflytekProperty.setLimitSendThirdAsrStreamIntervalTime(10);
        VtChannelSelectorVO vtChannelSelectorVO = new VtChannelSelectorVO();
        vtChannelSelectorVO.setTranslator(TranslatorNameEnum.IFLYTEK);
        TransLangSupportVO transLangSupportVO = new TransLangSupportVO();
        transLangSupportVO.setLangId(26);
        transLangSupportVO.setLanguageCode("cn");
        vtChannelSelectorVO.setVtFrom(transLangSupportVO);
        TransLangSupportVO vo = new TransLangSupportVO();
        vo.setLangId(122);
        vo.setLanguageCode("en");
        vtChannelSelectorVO.setVtTo(vo);
        IflytekVtServiceImpl iflytekAsrService = new IflytekVtServiceImpl(
                iflytekRtsrSubscriberPool,
                iflytekProperty,
                messageConsumer
        );
        iflytekAsrService.startOrEnd(WsApiCodeEnum.VT, FlagEnum.START, "1", vtChannelSelectorVO);
        String file1 = "/Users/tanx/Desktop/1728398922637.pcm";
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

        iflytekAsrService.startOrEnd(WsApiCodeEnum.VT, FlagEnum.END, "1", vtChannelSelectorVO);
    }

}
