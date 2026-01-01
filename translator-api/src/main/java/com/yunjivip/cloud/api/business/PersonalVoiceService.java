package com.yunjivip.cloud.api.business;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.exceptions.ExceptionUtil;
import cn.hutool.core.io.file.FileNameUtil;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.thread.ExecutorBuilder;
import cn.hutool.core.thread.NamedThreadFactory;
import cn.hutool.core.util.*;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.api.constants.PersonalVoiceStatus;
import com.yunjivip.cloud.api.dto.personalVoice.QueryVoiceVO;
import com.yunjivip.cloud.api.dto.personalVoice.StatusDTO;
import com.yunjivip.cloud.api.dto.personalVoice.VoiceDTO;
import com.yunjivip.cloud.api.message.DeviceConfigProfileMq;
import com.yunjivip.cloud.core.constants.RedisPrefixKey;
import com.yunjivip.cloud.core.enums.AudioFormatEnum;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.enums.TranslationModeEnum;
import com.yunjivip.cloud.core.enums.TranslatorNameEnum;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.PcmWavUtil;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.po.business.PersonalVoicePO;
import com.yunjivip.cloud.dubbo.service.business.PersonalVoiceDubboService;
import com.yunjivip.cloud.dubbo.vo.trans.TransLangSupportVO;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.provider.bigModel.f5tts.F5ttsServer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftASRServer;
import com.yunjivip.cloud.starter.provider.microsfot.MicrosoftPersonalVoiceServer;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVoiceCloneResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboReference;
import org.redisson.RedissonShutdownException;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.TimeoutUtils;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 个人语音 Service
 * <p>
 * Created by mike on 2025/05/26
 */
@Slf4j
@Service
public class PersonalVoiceService implements InitializingBean, DisposableBean, Runnable {

    @DubboReference
    private PersonalVoiceDubboService personalVoiceDubboService;
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    @Autowired
    private F5ttsServer f5ttsServer;
    @Autowired
    private MicrosoftConfig microsoftConfig;
    @Autowired
    private MicrosoftPersonalVoiceServer microsoftPersonalVoiceServer;
    @Autowired
    private DeviceConfigProfileMq deviceConfigProfileMq;
    @Autowired
    private MicrosoftASRServer microsoftASRServer;
    @Autowired
    private OSSClient ossClient;

    private final Duration taskPollDuration = Duration.ofSeconds(1); // 1秒轮询一次队列任务处理
    private final AtomicBoolean lazyRunQueueTaskStatus = new AtomicBoolean(false);
    private final ExecutorService executorService = ExecutorBuilder.create()
            .setThreadFactory(new NamedThreadFactory("personal-voice-", true))
            .setCorePoolSize(1)
            .setMaxPoolSize(1)
            .setKeepAliveTime(0)
            .buildFinalizable();
    // 声音克隆队列 key
    private static final String VOICE_CLONE_QUEUE_KEY = "voice_clone:queue";

    @Override
    public void afterPropertiesSet() {
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                // 检查数据库, 未执行的放入Redis队列
                try {
                    log.info("声音克隆 -> 开启同步数据库、Redis未完成任务");
                    List<String> checkStatusList = Stream.of(PersonalVoiceStatus.NOT_START, PersonalVoiceStatus.READY, PersonalVoiceStatus.CLONING, PersonalVoiceStatus.STOPED)
                            .map(Enum::name).collect(Collectors.toList());
                    List<PersonalVoicePO> notCompletedTasks = personalVoiceDubboService.getNotCompletedTasks(TranslatorNameEnum.MICROSOFT, checkStatusList);
                    if (CollUtil.isNotEmpty(notCompletedTasks)) {
                        Collection<Object> voiceVOList = notCompletedTasks.stream().map(PersonalVoiceService.this::wrapResult).collect(Collectors.toList());
                        redisTemplate.opsForList().rightPushAll(VOICE_CLONE_QUEUE_KEY, voiceVOList);
                    }
                    // 检查Redis队列任务，有任务将启动消费线程
                    Long queueSize = redisTemplate.opsForList().size(VOICE_CLONE_QUEUE_KEY);
                    if (queueSize != null && queueSize > 0) {
                        log.info("声音克隆 -> 同步到未完成任务数: {}", queueSize);
                        if (lazyRunQueueTaskStatus.compareAndSet(false, true)) {
                            executorService.execute(PersonalVoiceService.this);
                        }
                    }
                } catch (Exception e) {
                    log.error("初始化克隆任务失败", e);
                }
            }
        }, TimeUnit.SECONDS.toMillis(30));
    }

    @Override
    public void destroy() {
        // 停止前，取出Redis队列任务。更改状态为 STOPED
        List<Object> voiceList = redisTemplate.opsForList().range(VOICE_CLONE_QUEUE_KEY, 0, -1);
        if (voiceList != null) {
            for (Object item : voiceList) {
                QueryVoiceVO voiceVO = (QueryVoiceVO) item;
                try {
                    PersonalVoicePO voicePO = personalVoiceDubboService.getById(voiceVO.getDeviceTag(), voiceVO.getVoiceId());
                    updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.STOPED);
                    log.error("程序关闭，克隆任务已停止。deviceTag: {}, voiceId: {}", voiceVO.getDeviceTag(), voiceVO.getVoiceId());
                } catch (Exception e) {
                    log.error("程序关闭，克隆任务停止失败。deviceTag: {}, voiceId: {}", voiceVO.getDeviceTag(), voiceVO.getVoiceId(), e);
                }
            }
        }
        executorService.shutdown();
    }

    @Override
    public void run() {
        log.info("个人声音克隆，Redis队列任务轮询启动开始。。。");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                QueryVoiceVO voiceVO = (QueryVoiceVO) redisTemplate.opsForList().leftPop(VOICE_CLONE_QUEUE_KEY,
                        TimeoutUtils.toSeconds(taskPollDuration), TimeUnit.SECONDS);
                if (voiceVO != null) {
                    log.info("声音克隆，开始执行队列任务。{}", JSON.toJSONString(voiceVO));
                    PersonalVoicePO voicePO = personalVoiceDubboService.getById(voiceVO.getDeviceTag(), voiceVO.getVoiceId());
                    if (voicePO == null) {
                        log.warn("声音克隆任务不存在于数据库，跳过任务。tag: {}, voiceId: {}", voiceVO.getDeviceTag(), voiceVO.getVoiceId());
                        continue;
                    }
                    executeVoiceClone(voicePO);
                }
            } catch (Exception e) {
                Throwable cause = ExceptionUtil.getRootCause(e);
                if (cause instanceof RedissonShutdownException) {
                    log.warn("声音克隆任务执行异常，redis shutdown: {}", cause.getMessage());
                    break;
                }
                log.error("声音克隆任务执行异常", e);
            }
        }
    }

    private QueryVoiceVO wrapResult(PersonalVoicePO personalVoicePO) {
        if (personalVoicePO == null) return null;
        PersonalVoiceStatus status = null;
        JSONObject ttsConfigJson = personalVoicePO.getTtsConfigJson();
        if (MapUtil.isNotEmpty(ttsConfigJson)) {
            // 获取提供商配置，如果存在就返回结果；存在多个优先获取已成功克隆的状态
            status = ttsConfigJson.values().stream().map(JSONObject.class::cast)
                    .map(config -> config.getObject("status", PersonalVoiceStatus.class))
                    .filter(Objects::nonNull)
                    .min((a, b) -> {
                        if (a == PersonalVoiceStatus.SUCCESS) {
                            return -1;
                        } else if (b == PersonalVoiceStatus.SUCCESS) {
                            return -1;
                        } else {
                            return Comparator.<PersonalVoiceStatus>reverseOrder().compare(a, b);
                        }
                    }).orElse(null);
        }
        StatusDTO statusDTO = new StatusDTO().setDetailStatus(ObjectUtil.defaultIfNull(status, PersonalVoiceStatus.NOT_START));
        return new QueryVoiceVO().setDeviceTag(personalVoicePO.getDeviceTag())
                .setLangId(personalVoicePO.getLangId())
                .setVoiceId(personalVoicePO.getVoiceId())
                .setVoiceName(personalVoicePO.getVoiceName())
                .setVoiceText(personalVoicePO.getVoiceText())
                .setVoiceUrl(personalVoicePO.getVoiceUrl())
                .setDuration(Convert.toInt(personalVoicePO.getDuration()))
                .setEnabled(personalVoicePO.getEnabled())
                .setCreateTime(personalVoicePO.getCreateTime())
                .setUpdateTime(personalVoicePO.getUpdateTime())
                .setStatus(statusDTO.getStatus())
                .setDetailStatus(statusDTO.getDetailStatus());
    }

    /**
     * 创建语音
     */
    public QueryVoiceVO createVoice(VoiceDTO dto) {
        TransLangSupportVO langSupport = getLangSupport(dto.getLangId());
        if (langSupport == null) {
            throw new BusinessException(ResponseStatus.CHANNEL_NOT_FOUND);
        }
        MicrosoftConfig.VoiceClone voiceClone = microsoftConfig.getVoiceClone();
        if (voiceClone.getConsents().get(langSupport.getLanguageCode()) == null) {
            throw new BusinessException(ResponseStatus.VOICE_CLONE_LANG_NOT_SUPPORTED);
        }
        PersonalVoicePO voicePO = dto.toPersonalVoicePO();
        // 下载源语音字节流
        byte[] voiceBytes = HttpUtil.downloadBytes(dto.getVoiceUrl());
        if (voiceBytes == null || voiceBytes.length == 0) {
            throw new BusinessException(ResponseStatus.ASR_NOT_FOUND);
        }
        // 移除静音，保留人声
        voiceBytes = PcmWavUtil.removeSilence(voiceBytes);
        // 校验源语音时长, 不能少于5秒
        double durationSeconds = PcmWavUtil.getDurationSeconds(voiceBytes);
        if (durationSeconds < 5d) {
            log.error("个人声音克隆。录音时长太短，deviceTag: {}, durationSeconds: {}", dto.getDeviceTag(), durationSeconds);
            throw new BusinessException(ResponseStatus.VOICE_CLONE_TOO_SHORT);
        }
        voicePO.setDuration(durationSeconds);
        // 请求ASR识别文字
        String voiceText = microsoftASRServer.voiceToTextHttp(SnowFlake.nextStrId(), langSupport.getLanguageCode(), voiceBytes);
        if (StrUtil.isBlank(voiceText)) {
            throw new BusinessException(ResponseStatus.ASR_NOT_FOUND);
        }
        // 删除中英文标点符号
        String cleanVoiceText = ReUtil.delAll("[\\p{P}\\p{S}。，“”‘’！？；：《》（）【】、——…￥]", voiceText);
        // // 校验源语音文字, 不能少于10个字
        if (StrUtil.length(cleanVoiceText) < 10) {
            log.error("个人声音克隆。录音文字太少，deviceTag: {}, cleanVoiceText: {}", dto.getDeviceTag(), cleanVoiceText);
            throw new BusinessException(ResponseStatus.VOICE_CLONE_TOO_SHORT);
        }
        // 如果是pcm格式，需要进行转换为wav，再保存到oss
        AudioFormatEnum audioFormat = AudioFormatEnum.getEnum(voicePO.getVoiceExtension());
        if (audioFormat == AudioFormatEnum.PCM) {
            String sourceFilename = voicePO.getVoiceFileName();
            byte[] voiceWavBytes = PcmWavUtil.parse(voiceBytes, 16000);
            String ossKey = FileNameUtil.getPrefix(sourceFilename) + ".wav";
            String url = ossClient.put(OSSFolderEnum.VOICE_CLONE, ossKey, voiceWavBytes, ".wav");
            voicePO.setVoiceUrl(url);
            // 删除源pcm文件
            ossClient.delete(OSSFolderEnum.VOICE_CLONE, sourceFilename);
        }
        // 设置保存源语音文字
        voicePO.setVoiceText(voiceText);
        return wrapResult(personalVoiceDubboService.create(voicePO));
    }

    /**
     * 更新语音
     */
    public QueryVoiceVO updateVoice(VoiceDTO dto) {
        return wrapResult(personalVoiceDubboService.update(dto.toPersonalVoicePO()));
    }

    /**
     * 删除语音
     */
    public void deleteVoice(String deviceTag, String voiceId) {
        QueryVoiceVO voiceVO = getVoice(deviceTag, voiceId);
        if (voiceVO != null) {
            if (voiceVO.getDetailStatus().isCloning()) {
                throw new BusinessException(ResponseStatus.VOICE_CLONING_DELETE_NOT_ALLOWED);
            }
            if (personalVoiceDubboService.delete(deviceTag, voiceId)) {
                // 移除任务队列信息, -1: 从尾部到头删除一个元素
                redisTemplate.opsForList().remove(VOICE_CLONE_QUEUE_KEY, -1, voiceVO);
                // 删除声音克隆oss资源
                ossClient.delete(OSSFolderEnum.VOICE_CLONE, voiceId + ".wav");
                // 删除个人同意声明
                microsoftPersonalVoiceServer.deleteConsents(voiceId);
                // 删除微软语言信息
                microsoftPersonalVoiceServer.deletePersonalVoice(voiceId);
                // 有启用状态，才推送mq
                if (voiceVO.getEnabled() != null) {
                    // 发送mq 启用配置到到 ws-gateway
                    deviceConfigProfileMq.sendConfig(deviceTag);
                }
            }
        }
    }

    /**
     * 启用语音
     */
    public void enableVoice(String deviceTag, String voiceId, boolean enable) {
        if (personalVoiceDubboService.enable(deviceTag, voiceId, enable)) {
            // 发送mq 启用配置到到 ws-gateway
            deviceConfigProfileMq.sendConfig(deviceTag);
        }
    }

    /**
     * 查询语音信息
     */
    public QueryVoiceVO getVoice(String deviceTag, String voiceId) {
        return wrapResult(personalVoiceDubboService.getById(deviceTag, voiceId));
    }

    /**
     * 查询语音列表
     */
    public List<QueryVoiceVO> listVoice(String deviceTag) {
        return personalVoiceDubboService.list(deviceTag).stream()
                .map(this::wrapResult).collect(Collectors.toList());
    }

    /**
     * 克隆语音（异步）
     */
    public StatusDTO cloneVoice(String deviceTag, String voiceId) {
        PersonalVoicePO voicePO = personalVoiceDubboService.getById(deviceTag, voiceId);
        QueryVoiceVO voice = wrapResult(voicePO);
        if (voice == null) {
            throw new BusinessException(ResponseStatus.NOT_FOUND);
        }
        PersonalVoiceStatus status = voice.getDetailStatus();
        StatusDTO statusDTO = new StatusDTO().setVoiceId(voiceId).setDetailStatus(status);
        if (status == PersonalVoiceStatus.NOT_START || status == PersonalVoiceStatus.STOPED) {
            // 更新为准备就绪
            updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.READY);
            statusDTO.setDetailStatus(PersonalVoiceStatus.READY);
            // 延迟初始化队列消费线程处理
            if (lazyRunQueueTaskStatus.compareAndSet(false, true)) {
                executorService.execute(this);
            }
            // 放入克隆队列，等待消费线程处理
            Long queueSize = redisTemplate.opsForList().rightPush(VOICE_CLONE_QUEUE_KEY, wrapResult(voicePO));
            log.info("个人声音克隆，deviceTag: {}, voiceId: {} 加入队列，当前Redis队列任务数: {}",
                    voice.getDeviceTag(), voice.getVoiceId(), queueSize);
            return statusDTO.setTaskIndex(queueSize);
        }
        return statusDTO;
    }

    /**
     * 查询克隆状态
     */
    public Collection<StatusDTO> cloneStatus(String deviceTag, String[] voiceIds) {
        if (ArrayUtil.isEmpty(voiceIds)) return Collections.emptyList();
        Map<String, StatusDTO> statusMap = new HashMap<>();
        List<Object> voiceList = redisTemplate.opsForList().range(VOICE_CLONE_QUEUE_KEY, 0, -1);
        if (voiceList != null) {
            for (int i = 0; i < voiceList.size(); i++) {
                QueryVoiceVO voiceVO = (QueryVoiceVO) voiceList.get(i);
                if (!statusMap.containsKey(voiceVO.getVoiceId())
                        && StrUtil.equals(deviceTag, voiceVO.getDeviceTag())
                        && ArrayUtil.contains(voiceIds, voiceVO.getVoiceId())) {
                    StatusDTO statusDTO = new StatusDTO();
                    statusDTO.setVoiceId(voiceVO.getVoiceId());
                    statusDTO.setDetailStatus(voiceVO.getDetailStatus());
                    statusDTO.setTaskIndex((long) (i + 1));
                    statusMap.put(voiceVO.getVoiceId(), statusDTO);
                }
            }
        }
        // 过滤不在任务队列的数据
        String[] notInTaskQueueVoiceIds = Arrays.stream(voiceIds)
                .filter(voiceId -> !statusMap.containsKey(voiceId))
                .toArray(String[]::new);
        if (ArrayUtil.isEmpty(notInTaskQueueVoiceIds)) {
            return statusMap.values();
        }
        // 查数据库最新状态
        List<StatusDTO> notInTaskQueueResults = personalVoiceDubboService.getByIds(deviceTag, notInTaskQueueVoiceIds)
                .stream().map(this::wrapResult).map(vo -> {
                    StatusDTO statusDTO = new StatusDTO();
                    statusDTO.setVoiceId(vo.getVoiceId());
                    statusDTO.setDetailStatus(vo.getDetailStatus());
                    return statusDTO;
                }).collect(Collectors.toList());
        return CollUtil.addAll(notInTaskQueueResults, statusMap.values());
    }

    private String generateRandomVoiceName(String languageCode) {
        int randomLength = 5;
        String randomStrings;
        if ("zh-CN".equals(languageCode)) {
            randomStrings = "零一二三四五六七八九";
        } else {
            randomStrings = "0123456789";
        }
        return RandomUtil.randomString(randomStrings, randomLength);
    }

    /**
     * 执行语音克隆
     */
    private void executeVoiceClone(PersonalVoicePO voicePO) {
        long timeStart = System.currentTimeMillis();
        String statusName = null;
        try {
            TransLangSupportVO langSupport = getLangSupport(voicePO.getLangId());
            if (langSupport == null) {
                log.error("声音克隆，tts不支持此语言，langId: {}", voicePO.getLangId());
                // 更新为失败
                updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.FAILED);
                return;
            }
            MicrosoftConfig.VoiceClone voiceClone = microsoftConfig.getVoiceClone();
            String genText = voiceClone.getConsents().get(langSupport.getLanguageCode());
            if (StrUtil.isBlank(genText)) {
                log.error("声音克隆，不支持此克隆语言或缺少配置信息，langId: {}, langCode: {}",
                        voicePO.getLangId(), langSupport.getLanguageCode());
                // 更新为失败
                updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.FAILED);
                return;
            }
            // 随机声音名
            String voiceName = generateRandomVoiceName(langSupport.getLanguageCode());
            genText = genText.replace("{voiceName}", voiceName)
                    .replace("{company}", voiceClone.getCompany());

            // 更新为克隆中
            updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.CLONING);

            // 1、请求f5-tts，生成微软隐私协议语音
            byte[] consentsBytes = f5ttsServer.voiceClone(voicePO.getVoiceUrl(), voicePO.getVoiceText(), genText);

            // 2、保存隐私隐私协议语音到oss
            String ossKey = voicePO.getVoiceId() + ".wav";
            String consentsUrl = ossClient.put(OSSFolderEnum.VOICE_CLONE, ossKey, consentsBytes, ".wav");
            log.info("个人语音克隆，微软同意声明。consentsUrl: {}", consentsUrl);

            // 3、隐私协议录音上传
            microsoftPersonalVoiceServer.uploadConsents(voiceName, langSupport.getLanguageCode(),
                    voicePO.getVoiceId(), consentsBytes, null);

            // 4、上传声音训练文件
            MicrosoftVoiceCloneResponse trainingResult = microsoftPersonalVoiceServer.uploadTrainingVoices(voicePO.getVoiceId(), voicePO.getVoiceUrl());
            JSONObject ttsConfig = buildMicrosoftTtsConfig(trainingResult);
            voicePO.getTtsConfigJson().put(TranslatorNameEnum.MICROSOFT.name(), ttsConfig);

            // 5、更新最终结果
            personalVoiceDubboService.updateTtsConfigJson(voicePO.getId(), voicePO.getTtsConfigJson());
            statusName = (String) ttsConfig.get("status");
        } catch (BusinessException e) {
            log.error("执行声音克隆任务异常，业务异常", e);
            ResponseStatus responseStatus = ResponseStatus.ofValue(e.getCode());
            PersonalVoiceStatus status;
            if (responseStatus == ResponseStatus.VOICE_CLONE_FAIL) {
                status = PersonalVoiceStatus.CLONE_FAILED;
            } else if (responseStatus == ResponseStatus.VOICE_TRAIN_FAIL) {
                status = PersonalVoiceStatus.TRAIN_FAILED;
            } else {
                status = PersonalVoiceStatus.FAILED;
            }
            statusName = status.name();
            // 更新失败状态
            updateMicrosoftTtsCloneStatus(voicePO, status);
        } catch (Exception e) {
            log.error("执行声音克隆任务异常，未知异常", e);
            statusName = PersonalVoiceStatus.FAILED.name();
            updateMicrosoftTtsCloneStatus(voicePO, PersonalVoiceStatus.FAILED);
        } finally {
            log.info("个人语音克隆，执行任务结束。耗时：{} ms, voiceId: {}, status: {}",
                    System.currentTimeMillis() - timeStart, voicePO.getVoiceId(), statusName);
        }
    }

    /**
     * 更新克隆状态
     */
    private void updateMicrosoftTtsCloneStatus(PersonalVoicePO voicePO, PersonalVoiceStatus status) {
        JSONObject ttsConfigJson = voicePO.getTtsConfigJson();
        JSONObject ttsConfig = Optional.ofNullable(ttsConfigJson.getJSONObject(TranslatorNameEnum.MICROSOFT.name()))
                .orElseGet(JSONObject::new).fluentPut("status", status.name());
        ttsConfigJson.put(TranslatorNameEnum.MICROSOFT.name(), ttsConfig);
        voicePO.setTtsConfigJson(ttsConfigJson);
        personalVoiceDubboService.updateTtsConfigJson(voicePO.getId(), ttsConfigJson);
        log.info("个人语音克隆，当前克隆任务更新信息。voiceId: {}, status: {}", voicePO.getVoiceId(), status);
    }

    private JSONObject buildMicrosoftTtsConfig(MicrosoftVoiceCloneResponse trainingResult) {
        PersonalVoiceStatus status;
        JSONObject config = new JSONObject();
        if (trainingResult.isSuccess()) {
            status = PersonalVoiceStatus.SUCCESS;
            config.put("speakerProfileId", trainingResult.getSpeakerProfileId());
        } else {
            status = PersonalVoiceStatus.TRAIN_FAILED;
        }
        config.put("status", status.name());
        return config;
    }

    /**
     * 获取语言支持
     */
    private TransLangSupportVO getLangSupport(Integer langId) {
        Object object = redisTemplate.opsForHash().get(RedisPrefixKey.channelsLanguageMapKey(TranslationModeEnum.TTS, TranslatorNameEnum.MICROSOFT), langId.toString());
        return null != object ? (TransLangSupportVO) object : null;
    }
}
