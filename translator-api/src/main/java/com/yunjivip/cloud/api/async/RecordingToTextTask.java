package com.yunjivip.cloud.api.async;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.outreach.model.AsrRequest;
import com.yunjivip.cloud.api.property.RecordingToTextProperty;
import com.yunjivip.cloud.api.record.TtComponent;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.utils.okhttp.HttpMethod;
import com.yunjivip.cloud.core.utils.okhttp.OkUtil;
import com.yunjivip.cloud.dubbo.service.business.AsyncTransferService;
import com.yunjivip.cloud.gateway.token.TokenTools;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

/**
 * 录音转写任务
 *
 * @author witness
 * 2021-07-20
 */
@Slf4j
@Component
public class RecordingToTextTask {

    @Autowired
    private TtComponent apiTtComponent;

    @DubboReference
    private AsyncTransferService asyncTransferService;

    @Autowired
    private AsyncTT asyncTT;

    @Autowired
    @Qualifier(value = "recordingToTextExecutor")
    private AsyncTaskExecutor executor;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private SpringContextUtils contextUtils;

    @Autowired
    private RecordingToTextProperty recordingToTextProperty;

    ConcurrentHashMap<String, Map<String, String>> seqResultMap = new ConcurrentHashMap<>();


    public void invoke(AsyncVO asyncVO, ApiAuthEntity auth) {

        WebSocketListener listener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                log.info("已经连接");
                super.onOpen(webSocket, response);
            }

            @SneakyThrows
            @Override
            public void onMessage(WebSocket webSocket, String text) {
                log.info("进入msg" + text);
                JSONObject jsonObject = JSONObject.parseObject(text);
                String seq = (String) jsonObject.get("seq");
                if (StringUtils.isEmpty(seq))
                    return;
                String seqName = seq.split("/")[0];
                String textName = seq.split("/")[1];
                String returnText = (String) jsonObject.get("text");
                Map<String, String> stringStringMap = seqResultMap.get(seqName);
                if (null == stringStringMap) {
                    log.info("ResultMap：isEmpty");
//                    ConcurrentHashMap<String, String> returnTextMap = new ConcurrentHashMap<>();
                    stringStringMap = new ConcurrentHashMap<>();
                    stringStringMap.put(textName, StringUtils.isEmpty(returnText) ? "-" : returnText);
                    seqResultMap.put(seqName, stringStringMap);
//                    return;
                } else {
                    stringStringMap.put(textName, StringUtils.isEmpty(returnText) ? "-" : returnText);
                }
                log.info("StringMapSize：{},AsyncVoSize：{}", stringStringMap.size(), asyncVO.getRecordingToTextVOS().size());
                if (stringStringMap.size() == asyncVO.getRecordingToTextVOS().size())
                    //这里 seqs 暂时传null, 由于目前使用的是 CyclicBarrier 方式实现的所以这里不做处理
                    asyncTT.tt(stringStringMap, null, asyncVO, auth);
            }

            @Override
            public void onMessage(WebSocket webSocket, ByteString bytes) {
                super.onMessage(webSocket, bytes);
            }

            @Override
            public void onClosing(WebSocket webSocket, int code, String reason) {
                super.onClosing(webSocket, code, reason);
            }

            @Override
            public void onClosed(WebSocket webSocket, int code, String reason) {
                super.onClosed(webSocket, code, reason);
            }

            @Override
            public void onFailure(WebSocket webSocket, Throwable t, Response response) {
                super.onFailure(webSocket, t, response);
            }
        };
        log.info("token：{}", auth.getToken());
        List<RecordingToTextVO> list = asyncVO.getRecordingToTextVOS();
        try {
            byte[] encoder = TokenTools.encoder(auth.getToken());
            log.info("录音转写动态Token：{}", new String(encoder, StandardCharsets.UTF_8));
            Map<String, String> headers = new HashMap<>();
            headers.put("token", new String(encoder, StandardCharsets.UTF_8));
            headers.put("tokenVersion", "1");
            WebSocket webSocket = OkUtil.instance("ws://localhost:7999")
                    .headers(headers)
                    .method(HttpMethod.WS).initWs(listener);
            AsrRequest dto = new AsrRequest();
            dto.setFrom(asyncVO.getFromId());
            dto.setAction("asr");
            dto.setAsrFormat(asyncVO.getAsrFormat());
            dto.setDc(false);
            String seq = asyncVO.getAsrFormat() + System.currentTimeMillis();

            for (int i = 0; i < list.size(); i++) {
                dto.setFlag("start");
                dto.setSeq(seq + "/" + list.get(i).getName());
                log.info(JSON.toJSONString(dto));
                webSocket.send(dto.toJSONString());
                byte[] audioBytes = list.get(i).getAByte();
                int filePos = 0;
                while (filePos < audioBytes.length) {
                    int copyLength = Math.min(audioBytes.length - filePos, 100);
                    byte[] audio = Arrays.copyOfRange(audioBytes, filePos, filePos + copyLength);
                    filePos += copyLength;
                    webSocket.send(ByteString.of(ByteBuffer.wrap(audio)));
                    Thread.sleep(10);
                }
                dto.setFlag("end");
                log.info("end");
                webSocket.send(JSONObject.toJSONString(dto));
                Thread.sleep(10);
            }
        } catch (Exception e) {
            e.getMessage();
        }
    }


    @SneakyThrows
    public void conrrentInvoke(AsyncVO asyncVO, ApiAuthEntity auth) {
        long start = System.currentTimeMillis();
        List<Future<Map<String, JSONObject>>> futures = executorRecordingToAsync(asyncVO, auth);
        Iterator<Future<Map<String, JSONObject>>> iterator = futures.iterator();
        Map<Long, String> finalResult = new HashMap<>();
        Map<String, String> seqs = new HashMap<>();
        List<String> completeScheduleCount = new ArrayList<>();
        while (iterator.hasNext()) {
            Future<Map<String, JSONObject>> next = iterator.next();
            while (!next.isDone()) {
            }
            Map<String, JSONObject> resultMap = next.get();
            if (resultMap == null) {
                continue;
            }
            Set<String> keys = resultMap.keySet();
            Optional<String> first = keys.stream().findFirst();
            if (first.isPresent()) {
                String seq = first.get();
                JSONObject jsonText = resultMap.get(seq);
                String text = (String) jsonText.get("text");
                String oldSeq = seq;
                seq = seq.split("_")[0];
                completeScheduleCount.add(seq);
//                log.info("翻译响应数据, seq:{}, result：{}",seq,result);
                if (StringUtils.isBlank(text)) {
                    continue;
                }
                finalResult.put(Long.valueOf(seq), text);
                seqs.put(seq, oldSeq);
            }
        }
        long end = System.currentTimeMillis();
        log.info(String.format("录音转写消耗时间：%s/ms", (end - start)));
        Set<Long> finalKeys = finalResult.keySet();
        List<Long> keyList = finalKeys.stream().sorted().collect(Collectors.toList());
        Map<String, String> transTextMap = new HashMap<>();
        for (Long key : keyList) {
            String s = finalResult.get(key);
            transTextMap.put(String.valueOf(key), s);
            log.info(String.format("文件时间戳：%s, 识别文本：%s", key, s));
        }
        BigDecimal taskCount = new BigDecimal(asyncVO.getRecordingToTextVOS().size() + "");
        BigDecimal completeCount = new BigDecimal(completeScheduleCount.size() + "");
        BigDecimal percent = completeCount.divide(taskCount, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
        log.info("本次转写总任务数：{}, 完成任务数：{}, 完成度：{}", asyncVO.getRecordingToTextVOS().size(), completeScheduleCount.size(), percent.floatValue());
        //完成度在百分之95以上即算转写成功
//        if(percent.floatValue() >= 95){
        asyncTT.tt(transTextMap, seqs, asyncVO, auth);
//        }else{
//            asyncTransferService.updateTask(asyncVO.getOrderNo(), AsyncTransferStatusEnum.FAIL,null,null);
//        }
        redisTemplate.delete(String.format("%s:%s", RedisPrefixKey.RECORDING_TO_TEXT_TOKEN, asyncVO.getOrderNo()));
    }

    /**
     * 通过线程池执行异步转写
     *
     * @param asyncVO
     * @param auth
     * @return
     */
    public List<Future<Map<String, JSONObject>>> executorRecordingToAsync(AsyncVO asyncVO, ApiAuthEntity auth) {
        List<Future<Map<String, JSONObject>>> futures = new ArrayList<>();
        for (RecordingToTextVO recordingToTextVO : asyncVO.getRecordingToTextVOS()) {
            recordingToTextVO.setName(recordingToTextVO.getName().split("\\.")[0]);
            Future<Map<String, JSONObject>> future = executor.submit(execTask(recordingToTextVO, asyncVO, auth));
            futures.add(future);
        }
        return futures;
    }


    /**
     * 异步转写线程任务类
     *
     * @param vo
     * @param asyncVO
     * @param auth
     * @return
     */
    public Callable<Map<String, JSONObject>> execTask(RecordingToTextVO vo, AsyncVO asyncVO, ApiAuthEntity auth) {
        return new Callable<Map<String, JSONObject>>() {
            @Override
            public Map<String, JSONObject> call() throws Exception {
                CountDownLatch count = new CountDownLatch(1);
                Map<String, JSONObject> resultMap = new HashMap<>();
                WebSocketListener listener = new WebSocketListener() {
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
                        log.info("录音转写响应数据：{}", text);
                        JSONObject jsonText = JSONObject.parseObject(text);
                        String seq = (String) jsonText.get("seq");
                        if (StringUtils.isBlank(seq)) {
                            return;
                        }
                        count.countDown();
                        resultMap.put(seq, jsonText);
                        super.onMessage(webSocket, text);
                        webSocket.close(1001, "关闭连接");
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
                byte[] encoder = TokenTools.encoder(auth.getToken());
//                log.info("录音转写动态Token：{}",new String(encoder,StandardCharsets.UTF_8));
                Map<String, String> headers = new HashMap<>();
                headers.put("token", new String(encoder, StandardCharsets.UTF_8));
//                headers.put("token","eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MzkzNzU3MDgsImFwcEJpeklkIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.Oian6PXZDc4EgaRmKSt54dORiIu5fn5WSSrvFqe_xW8");
                headers.put("tokenVersion", "1");
                headers.put("taskNo", asyncVO.getOrderNo());
                WebSocket webSocket = OkUtil.instance("ws://localhost:7999")
                        .headers(headers)
                        .method(HttpMethod.WS).initWs(listener);

                AsrRequest asrRequest = new AsrRequest();
                asrRequest.setFrom(asyncVO.getFromId());
                asrRequest.setAction("asr");
                asrRequest.setFlag("start");
                asrRequest.setAsrFormat(asyncVO.getAsrFormat());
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
                //一个音频最多阻塞30秒
                count.await(30, TimeUnit.SECONDS);
                return resultMap;
            }
        };
    }


    /**
     * 通过线程池执行异步转写
     *
     * @param asyncVO
     * @param auth
     * @return
     */
    public List<Future<Map<String, JSONObject>>> executorRecordingToAsync2(AsyncVO asyncVO, ApiAuthEntity auth, boolean isOld) {
        long start = System.currentTimeMillis();
        List<Future<Map<String, JSONObject>>> futures = new ArrayList<>();
        CyclicBarrier cyclicBarrier = new CyclicBarrier(asyncVO.getRecordingToTextVOS().size(), () -> {
            try {
                log.info("录音转写完成，开始处理任务状态：{}", asyncVO.getOrderNo());
                Iterator<Future<Map<String, JSONObject>>> iterator = futures.iterator();
                Map<Long, String> finalResult = new HashMap<>();
                List<String> completeScheduleCount = new ArrayList<>();
                Map<String, String> seqMap = new HashMap<>();
                while (iterator.hasNext()) {
                    Future<Map<String, JSONObject>> next = iterator.next();
                    while (!next.isDone()) {
                    }
                    Map<String, JSONObject> resultMap = next.get();
                    if (resultMap == null) {
                        continue;
                    }
                    Set<String> keys = resultMap.keySet();
                    Optional<String> first = keys.stream().findFirst();
                    if (first.isPresent()) {
                        String seq = first.get();
                        String oldSeq = seq;
                        JSONObject jsonText = resultMap.get(seq);
                        String text = (String) jsonText.get("text");
                        seq = seq.split("_")[0];
                        completeScheduleCount.add(seq);
//                log.info("翻译响应数据, seq:{}, result：{}",seq,result);
                        if (StringUtils.isBlank(text)) {
                            continue;
                        }
                        finalResult.put(Long.valueOf(seq), text);
                        seqMap.put(seq, oldSeq);
                    }
                }
                long end = System.currentTimeMillis();
                log.info(String.format("录音转写消耗时间：%s/ms", (end - start)));
                Set<Long> finalKeys = finalResult.keySet();
                List<Long> keyList = finalKeys.stream().sorted().collect(Collectors.toList());
                Map<String, String> transTextMap = new HashMap<>();
                for (Long key : keyList) {
                    String s = finalResult.get(key);
                    transTextMap.put(String.valueOf(key), s);
                    log.info(String.format("文件时间戳：%s, 识别文本：%s", key, s));
                }
                BigDecimal taskCount = new BigDecimal(asyncVO.getRecordingToTextVOS().size() + "");
                BigDecimal completeCount = new BigDecimal(completeScheduleCount.size() + "");
                BigDecimal percent = completeCount.divide(taskCount, 2, RoundingMode.HALF_UP).multiply(new BigDecimal("100"));
                log.info("本次转写总任务数：{}, 完成任务数：{}, 完成度：{}", asyncVO.getRecordingToTextVOS().size(), completeScheduleCount.size(), percent.floatValue());
                if(transTextMap.isEmpty()){
                    log.info("录音转写之后无内容，标记为任务失败：{}", asyncVO.getOrderNo());
                    asyncTransferService.updateTask(asyncVO.getOrderNo(), AsyncTransferStatusEnum.FAIL,null,null, null);
                }else {
                    asyncTT.tt(transTextMap, seqMap, asyncVO, auth);
                }
                redisTemplate.delete(String.format("%s:%s", RedisPrefixKey.RECORDING_TO_TEXT_TOKEN, asyncVO.getOrderNo()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        String wsUrl = recordingToTextProperty.getWsUrl();
        log.info("连接ws地址: {}, 当前录音转写：{}, 切片音频数量：{}", wsUrl, asyncVO.getOrderNo(), asyncVO.getRecordingToTextVOS().size());
        for (RecordingToTextVO recordingToTextVO : asyncVO.getRecordingToTextVOS()) {
            recordingToTextVO.setName(recordingToTextVO.getName().split("\\.")[0]);
            Future<Map<String, JSONObject>> future = executor.submit(new CyclicBarrierTask(cyclicBarrier, recordingToTextVO, asyncVO, auth, asyncTransferService, isOld, wsUrl));
            futures.add(future);
        }
        return futures;
    }


    /**
     * 采用线程栅栏，当所有任务转写完毕，通过 CyclicBarrier 中的到达指定目标点执行处理任务结果解析
     */
    static class CyclicBarrierTask implements Callable<Map<String, JSONObject>> {

        private CyclicBarrier cyclicBarrier;

        private AsyncVO asyncVO;

        private ApiAuthEntity auth;

        private RecordingToTextVO vo;

        private String wsUrl;


        private boolean isOld;

        public CyclicBarrierTask(CyclicBarrier cyclicBarrier, RecordingToTextVO vo, AsyncVO asyncVO, ApiAuthEntity auth, AsyncTransferService asyncTransferService, boolean isOld,String wsUrl) {
            this.cyclicBarrier = cyclicBarrier;
            this.asyncVO = asyncVO;
            this.auth = auth;
            this.vo = vo;
            this.isOld = isOld;
            this.wsUrl=wsUrl;
//            log.info("WebSocket请求URL：{}",wsUrl);
            //创建任务之后，修改任务状态为转写中
            asyncTransferService.updateTask(asyncVO.getOrderNo(), AsyncTransferStatusEnum.DOING, null, null, null);
        }

        @Override
        public Map<String, JSONObject> call() throws Exception {
//            log.info("开始转写任务：{}",asyncVO.getOrderNo());
            Map<String, JSONObject> resultMap = new HashMap<>();
            WebSocketListener listener = new WebSocketListener() {
                @SneakyThrows
                @Override
                public void onClosed(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
                    if (1001 != code) {
                        cyclicBarrier.await();
                    }
                    super.onClosed(webSocket, code, reason);
                }

                @SneakyThrows
                @Override
                public void onClosing(@NotNull WebSocket webSocket, int code, @NotNull String reason) {
                    if (1001 != code) {
                        cyclicBarrier.await();
                    }
                    super.onClosing(webSocket, code, reason);
                }

                @SneakyThrows
                @Override
                public void onFailure(@NotNull WebSocket webSocket, @NotNull Throwable t, @Nullable Response response) {
                    cyclicBarrier.await();
                    super.onFailure(webSocket, t, response);
                }

                @SneakyThrows
                @Override
                public void onMessage(@NotNull WebSocket webSocket, @NotNull String text) {
                    log.info("录音转写响应数据：{}", text);
                    super.onMessage(webSocket, text);
                    JSONObject jsonText = JSONObject.parseObject(text);
                    String seq = (String) jsonText.get("seq");
                    if (StringUtils.isBlank(seq)) {
                        return;
                    }
                    resultMap.put(seq, jsonText);
                    cyclicBarrier.await();
                    webSocket.close(1001, "关闭连接");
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
            Map<String, String> headers = new HashMap<>();
            if(!isOld){
                String originToken = auth.getToken().trim();
                byte[] encoder = TokenTools.encoder(originToken);
                String token = new String(encoder, StandardCharsets.UTF_8);
                for (int i = 0; i < 50; i++) {
                    token = new String(encoder, StandardCharsets.UTF_8);
                    byte[] decoder = TokenTools.decoder(token.getBytes(StandardCharsets.UTF_8), 1);
                    String decoderToken = new String(decoder, StandardCharsets.UTF_8);
                    if (StringUtils.equals(originToken, decoderToken)) {
                        break;
                    }
                    encoder = TokenTools.encoder(originToken);
                }
//                log.info("录音转写动态Token：{}", token);
                headers.put("token", token);
//                headers.put("token","eyJhbGciOiJIUzI1NiJ9.eyJleHAiOjE2MzkzNzU3MDgsImFwcEJpeklkIjoidUZKbXVhcFNwZWJzMWJmcmV1U3k5VWhlcEd6VUxyZnMifQ.Oian6PXZDc4EgaRmKSt54dORiIu5fn5WSSrvFqe_xW8");
                headers.put("tokenVersion", "1");
            } else {
                headers.put("token", auth.getToken());
            }
            headers.put("taskNo", asyncVO.getOrderNo());
            String seq = String.format("%s_%s_%s_%s", vo.getName(), "TRANS_RECORD", asyncVO.getFromId(), System.currentTimeMillis());
            log.info("录音转写连接ws参数。url: {}, seq: {}, headers: {}", wsUrl, seq, headers);
            WebSocket webSocket = null;
            try {
                webSocket = OkUtil.instance(wsUrl)
                        .headers(headers)
                        .method(HttpMethod.WS).initWs(listener);
            } catch (Exception e) {
                log.error(e.getMessage());
            }
            log.info("录音转写开始调用远程转写服务：{}", asyncVO.getOrderNo());
            AsrRequest asrRequest = new AsrRequest();
            asrRequest.setFrom(asyncVO.getFromId());
            asrRequest.setAction("asr");
            asrRequest.setFlag("start");
            asrRequest.setAsrFormat(asyncVO.getAsrFormat());
            asrRequest.setDc(false);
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
            return resultMap;
        }

        /**
         * 校验token
         *
         * @param originToken
         * @param encoderToken
         * @return
         */
        public String validationToken(String originToken, String encoderToken) {
            StringBuilder rm = new StringBuilder("");
            int series = 0;
            //比较最后的10个字符
            for (int i = 1; i <= 10; i++) {
                if (series >= 5) {
                    break;
                }
                char c = encoderToken.charAt(encoderToken.length() - i);
                char c1 = originToken.charAt(originToken.length() - 1);
                if (c != c1) {
                    rm.append(c);
                    series = 0;
                } else {
                    series++;
                }
            }
            StringBuilder reverse = rm.reverse();
            return encoderToken.replace(reverse, "");
        }
    }

    @Component
    public final class SpringContextUtils implements ApplicationContextAware {

        private ApplicationContext context=null;

        @Override
        public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
            this.context=applicationContext;
        }

        public String getEnv(){
            return Arrays.stream(context.getEnvironment().getActiveProfiles()).findFirst().get();
        }
    }
}
