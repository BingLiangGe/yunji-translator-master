package com.yunjivip.cloud.api.async;

import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.dto.AsyncTransferCreateDTO;
import com.yunjivip.cloud.api.outreach.model.AsrRequest;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSCloudFolderEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import jodd.util.concurrent.ThreadFactoryBuilder;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * 录音转写异步类
 *
 * @author cyr
 * @date 2021/7/19
 */
@Slf4j
@Component
public class RecordingToTextAsync {

    @Resource
    private RecordingToTextTask recordingToTextTask;


    /**
     * 将此方法拆分为两个方法，下面的方法用于读取zip的音频流
     *
     * @param dto
     * @return
     * @throws IOException
     */
    @Async
    public void readZipByInputStream(List<RecordingToTextVO> list, AsyncTransferCreateDTO dto, ApiAuthEntity auth, String taskNo, boolean isOld) throws IOException {

        //TODO 同步转写
//        recordingToTextTask.invoke(AsyncVO.builder()
//                .fromId(dto.getFromId())
//                .recordingToTextVOS(list)
//                .toId(dto.getToId())
//                .asrFormat(StringUtils.isEmpty(dto.getAsrFormat()) ? "opus_ogg" : dto.getAsrFormat())
//                .fileName(dto.getFileName())
//                .orderNo(taskNo)
//                .build(), auth);
        //TODO 通过 CountDownLatch 实现的异步转写
//        recordingToTextTask.conrrentInvoke(AsyncVO.builder()
//                .fromId(dto.getFromId())
//                .toId(dto.getToId())
//                .recordingToTextVOS(list)
//                .asrFormat(StringUtils.isEmpty(dto.getAsrFormat())?"opus_ogg":dto.getAsrFormat())
//                .fileName(dto.getFileName())
//                .orderNo(taskNo)
//                .build(), auth);
        //TODO 通过 CyclicBarrier（线程栅栏） 实现的异步转写
        recordingToTextTask.executorRecordingToAsync2(AsyncVO.builder()
                .fromId(dto.getFromId())
                .toId(dto.getToId())
                .recordingToTextVOS(list)
                .asrFormat(StringUtils.isEmpty(dto.getAsrFormat()) ? "opus_ogg" : dto.getAsrFormat())
                .fileName(dto.getFileName())
                .orderNo(taskNo)
                .build(), auth, isOld);
    }

    /**
     * 从zip的inputStream中读出map<文件名，内容>
     *
     * @param ossClient
     * @param folder
     * @param fileName
     * @return
     */
    @SneakyThrows
    public List<RecordingToTextVO> validationVoice(OSSClient ossClient, OSSFolderEnum folder, String fileName) {
        InputStream inputStream = ossClient.getInputStream(folder, fileName);
        List<RecordingToTextVO> list = new ArrayList<>();
        ZipInputStream zip;
        zip = new ZipInputStream(inputStream);
        ZipEntry zipEntry;
        while ((zipEntry = zip.getNextEntry()) != null) {
            String filename = zipEntry.getName();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] byteTemp = new byte[1024];
            int num = -1;
            while ((num = zip.read(byteTemp, 0, byteTemp.length)) > -1) {
                byteArrayOutputStream.write(byteTemp, 0, num);
            }
            if (filename.contains("MACOSX"))
                continue;
            if(filename.contains("DS_Store"))
                continue;
            byte[] bytes = byteArrayOutputStream.toByteArray();
            String[] split = filename.split("/");
            //过滤第一个文件 第一个文件为zip文件包
            if(filename.contains("/")){
                if (split.length == 1) {
                    continue;
                }
                String name = filename.split("/")[1];
                if (StringUtils.isEmpty(name))
                    continue;
                list.add(RecordingToTextVO
                        .builder()
                        .name(name)
                        .aByte(bytes)
                        .build());
            } else {
                list.add(RecordingToTextVO
                        .builder()
                        .name(filename)
                        .aByte(bytes)
                        .build());
            }
        }
        return list;
    }

    /**
     * 从zip的inputStream中读出map<文件名，内容>
     *
     * @param ossClient
     * @param folder
     * @param fileName
     * @return
     */
    @SneakyThrows
    public List<RecordingToTextVO> validationVoice(OSSClient ossClient, OSSCloudFolderEnum folder, String fileName,ApiAuthEntity auth) {
        InputStream inputStream = ossClient.getInputStream(folder, fileName, auth);
        List<RecordingToTextVO> list = new ArrayList<>();
        ZipInputStream zip;
        zip = new ZipInputStream(inputStream);
        ZipEntry zipEntry;
        while ((zipEntry = zip.getNextEntry()) != null) {
            String filename = zipEntry.getName();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] byteTemp = new byte[1024];
            int num = -1;
            while ((num = zip.read(byteTemp, 0, byteTemp.length)) > -1) {
                byteArrayOutputStream.write(byteTemp, 0, num);
            }
            if (filename.contains("MACOSX"))
                continue;
            if(filename.contains("DS_Store"))
                continue;
            byte[] bytes = byteArrayOutputStream.toByteArray();
            String[] split = filename.split("/");
            //过滤第一个文件 第一个文件为zip文件包
            if(filename.contains("/")){
                if (split.length == 1) {
                    continue;
                }
                String name = filename.split("/")[1];
                if (StringUtils.isEmpty(name))
                    continue;
                list.add(RecordingToTextVO
                        .builder()
                        .name(name)
                        .aByte(bytes)
                        .build());
            } else {
                list.add(RecordingToTextVO
                        .builder()
                        .name(filename)
                        .aByte(bytes)
                        .build());
            }
        }
        return list;
    }


    @SneakyThrows
    public static void main(String[] args) {
        InputStream inputStream = new FileInputStream("D:/dev/audio/1638871435725.zip");
        List<RecordingToTextVO> list = new ArrayList<>();
        ZipInputStream zip;
        zip = new ZipInputStream(inputStream);
        ZipEntry zipEntry;
        while ((zipEntry = zip.getNextEntry()) != null) {
            String filename = zipEntry.getName();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] byteTemp = new byte[1024];
            int num = -1;
            while ((num = zip.read(byteTemp, 0, byteTemp.length)) > -1) {
                byteArrayOutputStream.write(byteTemp, 0, num);
            }
            if (filename.contains("MACOSX"))
                continue;
            if(filename.contains("DS_Store"))
                continue;
            byte[] bytes = byteArrayOutputStream.toByteArray();
            String[] split = filename.split("/");
            //过滤第一个文件 第一个文件为zip文件包
            if(filename.contains("/")){
                if (split.length == 1) {
                    continue;
                }
                String name = filename.split("/")[1];
                if (StringUtils.isEmpty(name))
                    continue;
                list.add(RecordingToTextVO
                        .builder()
                        .name(name)
                        .aByte(bytes)
                        .build());
            }else {
                filename=filename.split("\\.")[0];
                list.add(RecordingToTextVO
                        .builder()
                        .name(filename)
                        .aByte(bytes)
                        .build());
            }
        }
        RecordingToTextAsync async = new RecordingToTextAsync();
        AsyncTransferCreateDTO createDTO = new AsyncTransferCreateDTO();
        createDTO.setAsrFormat("opus_ogg");
        createDTO.setFromId(122);
        long start = System.currentTimeMillis();
        List<Future<Map<String, JSONObject>>> futures = async.executorRecordingToAsync(list, createDTO);
        Iterator<Future<Map<String, JSONObject>>> iterator = futures.iterator();
        Map<Long,String> finalResult=new HashMap<>();
        List<String> completeScheduleCount=new ArrayList<>();
        while(iterator.hasNext()){
            Future<Map<String, JSONObject>> next = iterator.next();
            while(!next.isDone()){
            }
            Map<String, JSONObject> resultMap = next.get();
            if(resultMap==null){
                continue;
            }
            Set<String> keys = resultMap.keySet();
            Optional<String> first = keys.stream().findFirst();
            if(first.isPresent()) {
                String seq = first.get();
                JSONObject jsonText = resultMap.get(seq);
                String text = (String) jsonText.get("text");
                seq = seq.split("_")[0];
                completeScheduleCount.add(seq);
//                log.info("翻译响应数据, seq:{}, result：{}",seq,result);
                if(StringUtils.isBlank(text)){
                    continue;
                }
                finalResult.put(Long.valueOf(seq), text);
            }
        }
        long end = System.currentTimeMillis();
        log.info(String.format("录音转写消耗时间：%s/ms",(end-start)));
        Set<Long> finalKeys = finalResult.keySet();
        List<Long> keyList = finalKeys.stream().sorted().collect(Collectors.toList());
        for (Long key : keyList) {
            String s = finalResult.get(key);
            log.info(String.format("文件时间戳：%s, 识别文本：%s",key,s));
        }
        BigDecimal completePercent = new BigDecimal(String.valueOf((completeScheduleCount.size() / list.size()) * 100));
        log.info("本次转写总任务数：{}, 完成任务数：{}, 完成度：{}",list.size(),completeScheduleCount.size(),completePercent.floatValue());
    }

    private final static ThreadPoolExecutor executor;

    static{
        executor=new ThreadPoolExecutor(5,5,60, TimeUnit.SECONDS,new LinkedBlockingQueue<>());
        executor.setThreadFactory(ThreadFactoryBuilder.create().setNameFormat("recording-%s-ThreadPool").get());
    }

    public List<Future<Map<String,JSONObject>>> executorRecordingToAsync(List<RecordingToTextVO> list,AsyncTransferCreateDTO dto){
        List<Future<Map<String,JSONObject>>> futures=new ArrayList<>();
        for (RecordingToTextVO recordingToTextVO : list) {
            Future<Map<String, JSONObject>> future = executor.submit(execTask(recordingToTextVO, dto));
            futures.add(future);
        }
        return futures;
    }



    public Callable<Map<String,JSONObject>> execTask(RecordingToTextVO vo,AsyncTransferCreateDTO dto){
        return new Callable<Map<String,JSONObject>>() {
            @Override
            public Map<String,JSONObject> call() throws Exception {
                CountDownLatch count=new CountDownLatch(1);
                Map<String,JSONObject> resultMap=new HashMap<>();
                WebSocketListener listener=new WebSocketListener() {
                    @Override
                    public void onClosed(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
                        count.countDown();
                        super.onClosed(webSocket, code, reason);
                    }

                    @Override
                    public void onClosing(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
                        count.countDown();
                        super.onClosing(webSocket, code, reason);
                    }

                    @Override
                    public void onFailure(@NotNull WebSocket webSocket, @NotNull Throwable t, @Nullable Response response) {
                        super.onFailure(webSocket, t, response);
                    }

                    @Override
                    public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
                        log.info("录音转写响应数据：{}",text);
                        JSONObject jsonText = JSONObject.parseObject(text);
                        String seq= (String) jsonText.get("seq");
                        if(StringUtils.isBlank(seq)){
                            return;
                        }
                        resultMap.put(seq,jsonText);
                        count.countDown();
                        super.onMessage(webSocket, text);
                    }

                    @Override
                    public void onMessage(@NotNull WebSocket webSocket, @NotNull ByteString bytes) {
                        super.onMessage(webSocket, bytes);
                    }

                    @Override
                    public void onOpen(@NotNull WebSocket webSocket, @NotNull Response response) {
                        super.onOpen(webSocket, response);
                    }
                };
                Map<String,String> headers=new HashMap<>();
                headers.put("token","eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MzkzNzU3MDgsImFwcEJpeklkIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.Oian6PXZDc4EgaRmKSt54dORiIu5fn5WSSrvFqe_xW8");
                headers.put("tokenVersion","1");
                WebSocket webSocket = OkUtil.instance("ws://localhost:7999")
                        .headers(headers)
                        .method(HttpMethod.WS).initWs(listener);

                AsrRequest asrRequest = new AsrRequest();
                asrRequest.setFrom(dto.getFromId());
                asrRequest.setAction("asr");
                asrRequest.setFlag("start");
                asrRequest.setAsrFormat(dto.getAsrFormat());
                asrRequest.setDc(false);
                String seq = String.format("%s_%s_%s", vo.getName(), asrRequest.getFrom(), System.currentTimeMillis());
                asrRequest.setSeq(seq);
                //start
                webSocket.send(asrRequest.toJSONString());

                byte[] audioBytes = vo.getAByte();
                int filePos = 0;
                while (filePos < audioBytes.length) {
                    int copyLength = Math.min(audioBytes.length - filePos, 100);
                    byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                    filePos += copyLength;
                    //doing
                    webSocket.send(ByteString.of(ByteBuffer.wrap(audio)));
                    Thread.sleep(10);
                }
                //end
                asrRequest.setFlag("end");
                webSocket.send(asrRequest.toJSONString());
                //一个音频最多等待60秒
                count.await(60,TimeUnit.SECONDS);
                return resultMap;
            }
        };
    }

}