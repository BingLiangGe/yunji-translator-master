package com.yunjivip.cloud.api.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.yunjivip.cloud.api.async.AsyncTransferCodeEnum;
import com.yunjivip.cloud.api.async.AsyncVO;
import com.yunjivip.cloud.api.async.RecordingToTextAsync;
import com.yunjivip.cloud.api.async.RecordingToTextVO;
import com.yunjivip.cloud.api.dto.AsyncTransferCreateDTO;
import com.yunjivip.cloud.api.dto.AsyncTransferQueryDTO;
import com.yunjivip.cloud.api.dto.AsyncTransferResultDTO;
import com.yunjivip.cloud.api.record.TextToTextAsyncComponent;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.JWTUtil;
import com.yunjivip.cloud.dubbo.service.business.AsyncTransferService;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransVO;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransferResultVO;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftServer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftTranscribeServer;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTRequest;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftTTResponse;
import com.yunjivip.cloud.starter.webflux.utils.TokenUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboReference;
import org.redisson.RedissonShutdownException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.TimeoutUtils;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;


/**
 * 录音转写controller
 *
 * @author: zsl
 * @date: 2021-07-19
 */
@Slf4j
@RestController
@RequestMapping("async/transfer")
public class AsyncTransferController implements InitializingBean, DisposableBean, Runnable {

    @DubboReference
    private AsyncTransferService asyncTransferService;

    @Autowired
    private RecordingToTextAsync recordingToTextAsync;

    @Autowired
    private OSSClient ossClient;

    @Autowired
    private TextToTextAsyncComponent textToTextAsyncComponent;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private MicrosoftTranscribeServer microsoftTranscribeServer;
    @Autowired
    private MicrosoftServer microsoftServer;

    // 录音转写队列 key
    private static final String ASYNC_TRANSFER_QUEUE_KEY = "async_transfer:queue";
    private static final int EXECUTE_BATCH_SIZE = 3; // 批量转写个数
    private final Duration taskPollDuration = Duration.ofSeconds(1); // 1秒轮询一次队列任务处理
    private final AtomicBoolean lazyRunQueueTaskStatus = new AtomicBoolean(false);
    private final ExecutorService readQueuePool = Executors.newSingleThreadExecutor();
    private final ExecutorService workPool = ExecutorBuilder.create()
            .setThreadFactory(new NamedThreadFactory("async_transfer-", true))
            .setCorePoolSize(Runtime.getRuntime().availableProcessors())
            .setMaxPoolSize(50)
            .setKeepAliveTime(60, TimeUnit.SECONDS)
            .buildFinalizable();

//    /**
//     * 创建任务
//     *
//     * @param mono
//     * @return
//     */
//    @PostMapping("/createTask")
//    public Mono<Response<String>> createTask(@RequestBody @Validated Mono<AsyncTransferCreateDTO> mono, ServerHttpRequest request) {
//        ApiAuthEntity auth = TokenUtils.getAuthEntity(request);
//        log.info("当前登录信息：{}",auth);
//        return mono.map(it -> {
//            List<RecordingToTextVO> recordingToText = null;
//            try {
//                //获取常规的存储bucket
//                OSSFolderEnum folder = OSSFolderEnum.getFolder(it.getFolder());
//                recordingToText = recordingToTextAsync.validationVoice(ossClient, folder, it.getFileName());
//            } catch (OSSException e) {
//                log.info("获取网盘 Bucket 存储的文件. filename：{}", it.getFileName());
//                //如果不属于常规的存储bucket, 表示从网盘中拉取下来的
//                OSSCloudFolderEnum folder = OSSCloudFolderEnum.getFolder(it.getFolder());
//                recordingToText = recordingToTextAsync.validationVoice(ossClient, folder, it.getFileName(), auth);
//            }
//            //todo 如果音频文件为空，直接拒绝任务
//            if (recordingToText == null || recordingToText.size() == 0) {
//                throw new BusinessException(ResponseStatus.ASYNC_TRANS_CREATE_TASK_FAIL_BY_VOICE_FILE_EMPTY);
//            }
//            String taskNo = asyncTransferService.createTask(it.getUserId(), it.getOssUrl(), it.getFileName(), it.getFromId(), it.getToId(), auth.getAppId());
//            if (StringUtils.isBlank(taskNo)) {
//                return Response.fail(ResponseStatus.ASYNC_TRANS_CREATE_TASK_FAIL);
//            }
//            try {
//                redisTemplate.opsForValue().set(String.format("%s:%s", RedisPrefixKey.RECORDING_TO_TEXT_TOKEN, taskNo), auth.getToken(), 6, TimeUnit.HOURS);
//                recordingToTextAsync.readZipByInputStream(recordingToText, it, auth, taskNo, false);
//            } catch (IOException e) {
//                log.error("录音转写翻译失败:", e);
//                asyncTransferService.updateTask(taskNo, AsyncTransferStatusEnum.FAIL, null, null);
//                return Response.fail(ResponseStatus.ASYNC_TRANS_FAIL);
//            }
//            return Response.ok(taskNo);
//        });
//    }

    @Override
    public void afterPropertiesSet() {
        // 启动时，检查Redis队列任务，有任务将启动消费线程
        Long queueSize = redisTemplate.opsForList().size(ASYNC_TRANSFER_QUEUE_KEY);
        if (queueSize != null && queueSize > 0) {
            if (lazyRunQueueTaskStatus.compareAndSet(false, true)) {
                readQueuePool.execute(this);
            }
        }
    }

    @Override
    public void destroy() {
        // 停止前，取出Redis队列任务。更改状态为 INIT
        List<Object> orderList = redisTemplate.opsForList().range(ASYNC_TRANSFER_QUEUE_KEY, 0, -1);
        if (orderList != null) {
            for (Object item : orderList) {
                String orderNo = (String) item;
                try {
                    asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.INIT, null, null, null);
                    log.error("程序关闭，录音转写任务已停止。orderNo: {}", orderNo);
                } catch (Exception e) {
                    log.error("程序关闭，录音转写更新失败。orderNo: {}", orderNo, e);
                }
            }
        }
        readQueuePool.shutdown();
        workPool.shutdown();
    }

    @Override
    public void run() {
        log.info("录音转写，Redis队列任务轮询启动开始。。。");
        Semaphore semaphore = new Semaphore(EXECUTE_BATCH_SIZE);
        while (!Thread.currentThread().isInterrupted()) {
            try {
                String orderNo = (String) redisTemplate.opsForList().leftPop(ASYNC_TRANSFER_QUEUE_KEY,
                        TimeoutUtils.toSeconds(taskPollDuration), TimeUnit.SECONDS);
                if (orderNo != null) {
                    workPool.execute(() -> {
                        try {
                            semaphore.acquire(); // 获取许可，如果没有可用许可则阻塞
                            try {
                                recordingToTextAsync(orderNo);
                            } finally {
                                semaphore.release(); // 释放许可
                            }
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    });
                }
            } catch (Exception e) {
                Throwable cause = ExceptionUtil.getRootCause(e);
                if (cause instanceof RedissonShutdownException) {
                    break;
                }
                log.error("录音转写获取队列任务异常", e);
            }
        }
    }

    /**
     * 创建任务
     *
     * @param mono
     * @return
     */
    @PostMapping("/createTask")
    public Mono<Response<String>> createTask(@RequestBody @Validated Mono<AsyncTransferCreateDTO> mono, ServerHttpRequest request) {
        ApiAuthEntity auth = TokenUtils.getAuthEntity(request);
        log.info("当前登录信息：{}", auth);
        return mono.map(it -> {
            TransLangSupportVO fromLangSupportVO;
            String supportedLanguage;
            if (it.getFromId() != null) {
                fromLangSupportVO = (TransLangSupportVO) redisTemplate.opsForHash().get(
                        RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT), it.getFromId());
                if (fromLangSupportVO == null) {
                    log.error("==> 无可用录音转写语言渠道: {}", it.getFromId());
                    return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND);
                }
                supportedLanguage = microsoftTranscribeServer.getSupportedLanguage(fromLangSupportVO.getLanguageCode());
                if (supportedLanguage == null) {
                    log.error("==> 当前语言不支持录音转写: {}", it.getFromId());
                    return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND);
                }
            }
            TransLangSupportVO toLangSupportVO;
            if (it.getToId() != null) {
                toLangSupportVO = (TransLangSupportVO) redisTemplate.opsForHash().get(
                        RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT), it.getToId());
                if (toLangSupportVO == null) {
                    log.error("==> 无可用翻译语言渠道: {}", it.getFromId());
                    return Response.fail(ResponseStatus.CHANNEL_NOT_FOUND);
                }
            }
            OSSFolderEnum folder = OSSFolderEnum.getFolder(it.getFolder());
            Boolean existFile = ossClient.exist(folder, it.getFileName());
            if (existFile != Boolean.TRUE) {
                return Response.fail(ResponseStatus.ASYNC_TRANS_NOT_FOUND);
            }
            String orderNo = asyncTransferService.createTask(it.getUserId(), it.getOssUrl(), it.getFileName(), it.getFromId(), it.getToId(), auth.getAppId());
            if (orderNo == null) {
                return Response.fail(ResponseStatus.ASYNC_TRANS_CREATE_TASK_FAIL);
            }
            // 延迟初始化队列消费线程处理
            if (lazyRunQueueTaskStatus.compareAndSet(false, true)) {
                readQueuePool.execute(this);
            }
            // 放入redis队列，等待消费线程处理
            redisTemplate.opsForList().rightPush(ASYNC_TRANSFER_QUEUE_KEY, orderNo);
            return Response.ok(orderNo);
        });
    }

    private void recordingToTextAsync(String orderNo) {
        File tempFile = null;
        try {
            AsyncTransVO transVO = asyncTransferService.getByOrderNo(orderNo);
            if (transVO == null) {
                return;
            }
            OSSFolderEnum folder = OSSFolderEnum.getFolderFormUrl(transVO.getFileUrl());
            log.info("==》录音转写，获取oss文件成功、准备进行转写。orderNo: {}, file: {}", orderNo, folder.getFolder() + transVO.getFileName());
            TransLangSupportVO fromLangSupportVO = Optional.ofNullable(transVO.getFromId()).map(langId ->
                            (TransLangSupportVO) redisTemplate.opsForHash().get(
                                    RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.ASR, TranslatorNameEnum.MICROSOFT), langId))
                    .orElse(null);
            TransLangSupportVO toLangSupportVO = Optional.ofNullable(transVO.getToId()).map(langId ->
                            (TransLangSupportVO) redisTemplate.opsForHash().get(
                                    RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.MICROSOFT), langId))
                    .orElse(null);

            String supportedLanguage = Optional.ofNullable(fromLangSupportVO).map(TransLangSupportVO::getLanguageCode).orElse(null);
            // 1、更新状态为doing
            asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.DOING, null, null, null);
            String key = folder.getFolder() + transVO.getFileName();
            // 2、下载录音文件
            log.info("录音转写。开始下载录音文件：{}", key);
            String extension = FileNameUtil.getSuffix(transVO.getFileName());
            tempFile = FileUtil.createTempFile(orderNo + "-", "." + extension, new File("microsoft-transcribe"), true);
            try {
                ossClient.downloadFile(key, tempFile.getAbsolutePath());
                log.info("录音转写。下载录音文件成功, key: {}, downloadPath: {}", key, tempFile.getAbsolutePath());
            } catch (Exception e) {
                log.error("==》转录文件下载失败, {}", key);
                FileUtil.del(tempFile);
                asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, "download failed");
                return;
            }
            // 3、调用微软录音转写
            JSONObject data = microsoftTranscribeServer.recordingToText(tempFile, orderNo, supportedLanguage != null ? Collections.singletonList(supportedLanguage) : null);
            if (data == null || data.getString("code") != null) {
                String msg = null;
                if (data != null && data.getString("code") != null) {
                    String errorCode = ObjectUtil.defaultIfNull((String) JSONPath.eval(data, "$.innerError.code"), data.getString("code"));
                    msg = AsyncTransferCodeEnum.getByCode(errorCode).name();
                }
                asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, msg);
                return;
            }
            Long durationMilliseconds = data.getLong("durationMilliseconds");
            List<AsyncTransferResultDTO.PhrasesDTO> phrasesList = data.getJSONArray("phrases")
                    .stream().map(e -> {
                        JSONObject item = (JSONObject) e;
                        return new AsyncTransferResultDTO.PhrasesDTO()
                                .setDurationMilliseconds(item.getLong("durationMilliseconds"))
                                .setOffsetMilliseconds(item.getLong("offsetMilliseconds"))
                                .setText(item.getString("text"));
                    }).collect(Collectors.toList());
            if (phrasesList.isEmpty()) {
                asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, "empty phrases");
                return;
            }
            AsyncTransferResultDTO resultDTO = AsyncTransferResultDTO.builder().taskNo(orderNo)
                    .fromDataLangId(transVO.getFromId())
                    .toDataLangId(transVO.getToId())
                    .durationMilliseconds(durationMilliseconds)
                    .allTexts(((JSONArray) JSONPath.eval(data, "$.combinedPhrases.text")).stream()
                            .map(String.class::cast).toArray(String[]::new))
                    .list(phrasesList).build();
            if (StrUtil.isAllBlank(resultDTO.getAllTexts())) {
                asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, "empty phrases");
                return;
            }
            if (toLangSupportVO != null && !transVO.getToId().equals(transVO.getFromId())) {
                log.info("==》录音转写成功、准备进行翻译。orderNo: {}", orderNo);
                // 4、调用批量TT翻译结果
                batchTranslate(phrasesList, fromLangSupportVO, toLangSupportVO);
            }
            // 5、保存json结果文件到oss
            String prefix = FileNameUtil.getPrefix(transVO.getFileName());
            String suffix = ".json";
            String ossResultKey = prefix + suffix;
            ByteArrayInputStream saveOssStream = IoUtil.toStream(resultDTO.toString(), StandardCharsets.UTF_8);
            ossClient.put(OSSFolderEnum.RECORDING_TO_TEXT_TEXT, ossResultKey, saveOssStream,
                    saveOssStream.available(), suffix);

            // 5、更新任务状态为成功
            String targetOssUrl = ossClient.url(OSSUrlGetRequestParams.builder().folder(OSSFolderEnum.RECORDING_TO_TEXT_TEXT).key(ossResultKey).build());
            targetOssUrl = targetOssUrl.replaceFirst("http", "https"); // 保存为https协议
            asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.SUCCESS, transVO.getFileUrl(), targetOssUrl, null);
            log.info("==》录音转写结束、转写成功。orderNo: {}", orderNo);
        } catch (Exception e) {
            log.error("录音转写翻译失败:", e);
            asyncTransferService.updateTask(orderNo, AsyncTransferStatusEnum.FAIL, null, null, AsyncTransferCodeEnum.UnexpectedError.name());
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private void batchTranslate(List<AsyncTransferResultDTO.PhrasesDTO> phrasesList, TransLangSupportVO from, TransLangSupportVO to) {
        List<String> texts = phrasesList.stream().map(AsyncTransferResultDTO.PhrasesDTO::getText).collect(Collectors.toList());
        MicrosoftTTResponse response = microsoftServer.ttNew(MicrosoftTTRequest.builder()
                .texts(texts)
                .sourcesLanguageCode(Optional.ofNullable(from).map(TransLangSupportVO::getLanguageCode).orElse(null))
                .targetLanguageCode(to.getLanguageCode())
                .build());
        List<MicrosoftTTResponse.Result> results = response.getResults();
        if (CollUtil.isNotEmpty(results)) {
            for (int i = 0; i < texts.size(); i++) {
                List<MicrosoftTTResponse.Translation> translations = results.get(i).getTranslations();
                if (CollUtil.isNotEmpty(translations)) {
                    String text = translations.get(0).getText();
                    phrasesList.get(i).setToText(text);
                }
            }
        }
    }

    /**
     * 获取语言支持
     */
    private TransLangSupportVO getLang(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TT, TranslatorNameEnum.NIU), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }

    /**
     * 创建任务
     *
     * @param mono
     * @return
     */
    @PostMapping("/createSubTask")
    public Mono<Response<String>> createSubTask(@RequestBody @Validated Mono<AsyncTransferCreateDTO> mono, ServerHttpRequest request) {
        ApiAuthEntity auth = TokenUtils.getAuthEntity(request);
        return mono.map(it -> {
            String taskNo = asyncTransferService.createSubTask(it.getOssUrl(), it.getFromId(), it.getToId());
            if (StringUtils.isBlank(taskNo)) {
                return Response.fail(ResponseStatus.ASYNC_TRANS_CREATE_TASK_FAIL);
            }
            try {
                log.info("TaskNo：{}", taskNo);
                textToTextAsyncComponent.transfer(taskNo, it.getOssUrl(), AsyncVO.builder()
                        .fromId(it.getFromId())
                        .toId(it.getToId())
                        .asrFormat("opus_ogg")
                        .build(), auth);
            } catch (Exception e) {
                log.error("录音转写翻译失败:", e);
                asyncTransferService.updateTask(taskNo, AsyncTransferStatusEnum.FAIL, null, null, null);
                return Response.fail(ResponseStatus.ASYNC_TRANS_FAIL);
            }
            return Response.ok(taskNo);
        });
    }

    /**
     * 查询任务
     *
     * @param mono
     * @return
     */
    @PostMapping("/queryOrder")
    public Mono<Response<AsyncTransferResultVO>> queryOrder(@RequestBody Mono<AsyncTransferQueryDTO> mono) {
        return mono.map(it -> asyncTransferService.queryOrder(it.getOrderNo()));
    }

    /**
     * 查询任务
     *
     * @param mono
     * @return
     */
    @PostMapping("/queryOrders")
    public Mono<Response<List<AsyncTransferResultVO>>> queryOrders(@RequestBody Mono<AsyncTransferQueryDTO> mono) {
        return mono.map(it -> Response.ok(asyncTransferService.queryOrders(it.getOrderNos())));
    }

    /**
     * 删除
     *
     * @param orderNo
     * @return
     */
    @GetMapping("/del/{orderNo}")
    public Mono<Response<Void>> del(@PathVariable("orderNo") String orderNo) {
        return Mono.just(orderNo).map(item -> {
            asyncTransferService.del(orderNo);
            return Response.ok();
        });
    }

    /**
     * 录音转写任务未执行的补偿方案
     */
//    @Scheduled(cron = "0/10 * * * * ?")
    private void taskSchedule() {
        List<AsyncTransVO> asyncTransVOS = asyncTransferService.queryNotTransferTask();
//        log.info("录音转写定时任务，扫描初始化 currentTime - createTime >= {},并且 <= {} 未转写的任务数量：{}", "1分钟", "1小时", asyncTransVOS.size());
        for (AsyncTransVO asyncTransVO : asyncTransVOS) {
            //在查询一遍防止多线程情况下该任务状态已改变
            AsyncTransferResultVO asyncTransferResultVO = asyncTransferService.queryByOrderNo(asyncTransVO.getOrderNo());
            if (asyncTransferResultVO != null && asyncTransferResultVO.getStatus() == 0) {
                AsyncTransferCreateDTO createDTO = new AsyncTransferCreateDTO();
                createDTO.setFromId(asyncTransVO.getFromId());
                createDTO.setToId(asyncTransVO.getToId());
                createDTO.setAsrFormat("opus_ogg");
                createDTO.setFileName(asyncTransVO.getFileName());
                createDTO.setUserId(asyncTransVO.getCreateUser());
                createDTO.setFolder(OSSFolderEnum.RECORDING_TO_TEXT_VOICE.getFolder());
                ApiAuthEntity auth = ApiAuthEntity.builder()
                        .token(getToken())
                        .tag("2abce5aed32d")
                        .appBizId("uFJmuapSpebs1bfreuSy9UhepGzULrfs")
                        .build();
                if (asyncTransVO.getTransType() == 0) {
                    try {
                        log.info("开始转写录音任务, orderNo：{}.", asyncTransVO.getOrderNo());
                        //录音转写
                        List<RecordingToTextVO> recordingToTextVOS = recordingToTextAsync.validationVoice(ossClient, OSSFolderEnum.RECORDING_TO_TEXT_VOICE, asyncTransVO.getFileName());
                        if (recordingToTextVOS == null || recordingToTextVOS.size() <= 0) {
                            log.error("定时任务录音转写失败，原因：空的音频文件, 地址：{}", asyncTransVO.getFileUrl());
                            continue;
                        }
                        recordingToTextAsync.readZipByInputStream(recordingToTextVOS, createDTO, auth, asyncTransVO.getOrderNo(), true);
                    } catch (IOException e) {
                        log.error("定时录音转写任务执行失败, 音频地址：{}, 原因：{}", asyncTransVO.getFileUrl(), e);
                        asyncTransferService.updateTask(asyncTransVO.getOrderNo(), AsyncTransferStatusEnum.FAIL, null, null, null);
                    }
                } else if (asyncTransVO.getTransType() == 1) {
                    //文本转写
                    try {
                        log.info("开始转写文本任务，orderNo：{}", asyncTransVO.getOrderNo());
                        textToTextAsyncComponent.transfer(asyncTransVO.getOrderNo(), asyncTransVO.getFileUrl(), AsyncVO.builder()
                                .fromId(asyncTransVO.getFromId())
                                .toId(asyncTransVO.getToId())
                                .asrFormat("opus_ogg")
                                .build(), auth);
                    } catch (Exception e) {
                        log.error("定时文本转写任务执行失败, orderNo：{}, 文本地址：{}, 原因：{}", asyncTransVO.getOrderNo(), asyncTransVO.getFileUrl(), e);
                        asyncTransferService.updateTask(asyncTransVO.getOrderNo(), AsyncTransferStatusEnum.FAIL, null, null, null);
                    }
                } else {
                    log.error("错误的任务类型：{}, orderNo：{}", asyncTransVO.getTransType(), asyncTransVO.getOrderNo());
                }
            }
        }
    }

    //获取token
    public String getToken() {
        String tag = "2abce5aed32d";
        Object o = redisTemplate.opsForValue().get(String.format("%s:%s", RedisPrefixKey.ASYNC_TRANS_SCHEDULING_TOKEN_KEY, tag));
        String token = null;
        if (o == null) {
            Map<String, String> claims = new HashMap<>();
            claims.put("tag", tag);
            claims.put("appBizId", "uFJmuapSpebs1bfreuSy9UhepGzULrfs");
            String appKey = "QfdXkTqvbyofCOLe";
            token = JWTUtil.createJWTToken(appKey, claims, 7L, TimeUnit.DAYS);
            redisTemplate.opsForValue().set(String.format("%s:%s", RedisPrefixKey.ASYNC_TRANS_SCHEDULING_TOKEN_KEY, tag), token, 5, TimeUnit.DAYS);
        } else {
            token = String.valueOf(o);
        }
        return token;
    }

}
