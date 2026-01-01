package com.yunjivip.cloud.api.async;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.TtRequest;
import com.yunjivip.cloud.api.record.TtComponent;
import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.enums.WsApiCodeEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.service.business.AsyncTransferService;
import com.yunjivip.cloud.dubbo.service.trans.TransMonitorLogDubboService;
import com.yunjivip.cloud.dubbo.vo.AsyncTransferItemVO;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.dom4j.Document;
import org.dom4j.DocumentHelper;
import org.dom4j.Element;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author cyr
 * @date 2021/7/24
 */
@Slf4j
@Component
public class AsyncTT {

    @Autowired
    private TtComponent apiTtComponent;

    @DubboReference
    private AsyncTransferService asyncTransferService;

    @DubboReference
    private TransMonitorLogDubboService transMonitorLogDubboService;

    private static final int PAGE_SIZE = 20;

    Map<String, String> resultMap = new ConcurrentHashMap<>();


    @Async
    public void tt(Map<String, String> map, Map<String, String> seqs, AsyncVO asyncVO, ApiAuthEntity auth) throws Exception {
        log.info("---------音频转换完毕，开始文本翻译");
        cover2Xml(map, seqs, asyncVO, auth);
    }

    /**
     * 文本转文本
     *
     * @param transFile
     * @param asyncVO
     */
    private void cover2Xml(Map<String, String> transFile, Map<String, String> seqs, AsyncVO asyncVO, ApiAuthEntity auth) throws Exception {
        List<String> keys = transFile.keySet().stream()
                .sorted(Comparator.comparing(
                        String::toString, (b, c) -> {
                            long time1 = Long.parseLong(b.split("\\.")[0]);
                            long time2 = Long.parseLong(c.split("\\.")[0]);
                            if (time1 - time2 > 0) {
                                return 1;
                            }
                            if (time1 - time2 < 0) {
                                return -1;
                            }
                            return 0;
                        }
                ))
                .collect(Collectors.toList());

        List<AsyncTransferItemVO> targetResult = new ArrayList<>();
        List<AsyncTransferItemVO> sourceResult = new ArrayList<>();
        Document source = null;
        Document target = null;
        //如果语言不一样，直接去调用tt翻译
//        String sid = SnowFlake.nextStrId();
        for (String key : keys) {
            String sid = SnowFlake.nextStrId();
            String text = transFile.get(key);
            TtRequest ttRequest = new TtRequest();
            ttRequest.setText(text);
            ttRequest.setFrom(asyncVO.getFromId());
            ttRequest.setTo(asyncVO.getToId());
            ttRequest.setSid(sid);
            //原文本
            sourceResult.add(AsyncTransferItemVO.builder()
                    .from(asyncVO.getFromId())
                    .to(asyncVO.getToId())
                    .fromText(text)
                    .interval(Long.parseLong(key.split("\\.")[0]))
                    .uuid(SnowFlake.nextStrId())
                    .createTime(Long.parseLong(asyncVO.getFileName().split("\\.")[0]))
                    .build());

            String toText = "";
            long start = System.currentTimeMillis();
            //翻译文本
            if(asyncVO.getFromId().intValue() != asyncVO.getToId()){
                toText = apiTtComponent.translation(WsApiCodeEnum.TT, ttRequest, sid, text, auth);
            }else{
                toText=text;
            }
            AsyncTransferItemVO build = AsyncTransferItemVO.builder()
                    .from(asyncVO.getFromId())
                    .to(asyncVO.getToId())
                    .fromText(text)
                    .interval(Long.parseLong(key.split("\\.")[0]))
                    .to(asyncVO.getToId())
                    .uuid(SnowFlake.nextStrId())
                    .toText(toText)
                    .createTime(Long.parseLong(asyncVO.getFileName().split("\\.")[0]))
                    .build();
            targetResult.add(build);
            long end =System.currentTimeMillis();
            transMonitorLogDubboService.updateTtResponse(seqs.get(key), JSONObject.toJSONString(build), asyncVO.getToId(), (end- start), false);
        }
        source = getXml(transFile, targetResult);
        target = getXml(transFile, targetResult);

        log.info("---------文本翻译完毕，上传oss");
        String sourceOssKey = SnowFlake.nextStrId() + ".xml";
        String targetOssKey = SnowFlake.nextStrId() + ".xml";
        OSSClient builder = OSSClient.builder(OSSBucketEnum.YJ_SPEECH);
        //上传原文本
        String sourceOssUrl = OSSClient.builder(OSSBucketEnum.YJ_SPEECH).put(OSSFolderEnum.RECORDING_TO_TEXT_TEXT, sourceOssKey, new ByteArrayInputStream(source.asXML().getBytes(StandardCharsets.UTF_8)))
                .url(OSSUrlGetRequestParams.builder()
                        .key(sourceOssKey)
                        .folder(OSSFolderEnum.RECORDING_TO_TEXT_TEXT)
                        .shutDown(Boolean.TRUE)
                        .build()
                );
        //上传翻译文本
        String targetOssUrl = OSSClient.builder(OSSBucketEnum.YJ_SPEECH).put(OSSFolderEnum.RECORDING_TO_TEXT_TEXT, targetOssKey, new ByteArrayInputStream(target.asXML().getBytes(StandardCharsets.UTF_8)))
                .url(OSSUrlGetRequestParams.builder()
                        .key(targetOssKey)
                        .folder(OSSFolderEnum.RECORDING_TO_TEXT_TEXT)
                        .shutDown(Boolean.TRUE)
                        .build()
                );
        log.info("---------保存文本文件");
        log.info("开始更新任务状态, 任务ID：{}",asyncVO.getOrderNo());
        asyncTransferService.updateTask(asyncVO.getOrderNo(), AsyncTransferStatusEnum.SUCCESS, sourceOssUrl, targetOssUrl, null);
    }


    /**
     * 拼接xml
     *
     * @param transFile
     * @param result
     * @return
     */
    private Document getXml(Map<String, String> transFile, List<AsyncTransferItemVO> result) {
        int remainder = transFile.size() % PAGE_SIZE;
        int page = transFile.size() / PAGE_SIZE;
        Document document = DocumentHelper.createDocument();
        Element root = document.addElement("dataList");
        page = remainder != 0 ? page + 1 : page;
        for (int i = 1; i <= page; i++) {
            Element action = root.addElement("action");
            action.addAttribute("page", i + "");
            Element array = action.addElement("array");
            int startIndex = (i - 1) * PAGE_SIZE;
            int endIndex = (Math.min(i * PAGE_SIZE, result.size()));
            result.subList(startIndex, endIndex).forEach(itemVO -> array.addElement("data").addText(JSONObject.toJSONString(itemVO)));
        }
        return document;
    }

    public static void main(String[] args) {
        int a = 10;
        int b = 3;
        System.out.println(a % b);
        System.out.println(a / b);
        System.out.println((Math.min(1 * PAGE_SIZE, 10)));
    }
}
