package com.yunjivip.cloud.api.record;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.async.AsyncVO;
import com.yunjivip.cloud.api.outreach.model.TtRequest;
import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.dubbo.service.business.AsyncTransferService;
import com.yunjivip.cloud.dubbo.vo.AsyncTransferItemVO;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * 录音转写文本转写异步类
 *
 * @author zsl
 * @date 2021/7/19
 */
@Slf4j
@Component
public class TextToTextAsyncComponent {

    @DubboReference
    private AsyncTransferService asyncTransferService;

    @Autowired
    private TtComponent ttComponent;

    @Async
    public void transfer(String orderNo, String fileUrl, AsyncVO asyncVO, ApiAuthEntity auth) {
        log.info("异步转写 -> [开始]");
        try {
            OSSClient ossClient = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
            byte[] sourceByteArray = OkUtil.instance(fileUrl).method(HttpMethod.GET).executeBytes();
            if (null == sourceByteArray){
                throw new BusinessException(ResponseStatus.ASYNC_TRANS_FAIL);
            }
            SAXReader reader = new SAXReader();
            Document document = reader.read(new ByteArrayInputStream(sourceByteArray));

            Element rootElement = document.getRootElement();
            List<Element> actions = rootElement.elements("action");
//            String sid = SnowFlake.nextStrId();
            for (Element action : actions) {
                List<Element> dataList = action.element("array").elements();
                for (Element data : dataList) {
                    String sid = SnowFlake.nextStrId();
                    AsyncTransferItemVO vo = JSONObject.parseObject(data.getText(), AsyncTransferItemVO.class);
                    //记录原目标语言，这里变为tt源语言
                    String fromText = vo.getFromText();
                    //同语言不进行第三方调用
                    if(asyncVO.getFromId().intValue()==asyncVO.getToId()){
                        vo.setToText(fromText);
                    }else{
                        TtRequest ttRequest = new TtRequest();
                        ttRequest.setText(fromText);
                        ttRequest.setFrom(asyncVO.getFromId());
                        ttRequest.setTo(asyncVO.getToId());
                        ttRequest.setSid(sid);
                        vo.setToText(ttComponent.translation(WsApiCodeEnum.TT, ttRequest, sid, fromText, auth));
                    }
                    vo.setFromText(fromText);
                    vo.setFrom(asyncVO.getFromId());
                    vo.setTo(asyncVO.getToId());
                    vo.setUserId(auth.getUserId());
                    vo.setAppId(auth.getAppId());
                    data.setText(JSONObject.toJSONString(vo));
                }
            }

            String ossKey = SnowFlake.nextStrId() + ".xml";
            String targetOssUrl = ossClient.put(OSSFolderEnum.RECORDING_TO_TEXT_TEXT, ossKey, new ByteArrayInputStream(document.asXML().getBytes(StandardCharsets.UTF_8)))
                    .url(OSSUrlGetRequestParams.builder()
                            .key(ossKey)
                            .folder(OSSFolderEnum.RECORDING_TO_TEXT_TEXT)
                            .shutDown(Boolean.TRUE)
                            .build()
                    );
            log.info("异步转写 -> [TT] -> 开始更新任务状态.");
            asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.SUCCESS, fileUrl, targetOssUrl, null);
        } catch (Exception e) {
            log.error("文本转写失败", e);
            asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, null);
        }
    }
}
