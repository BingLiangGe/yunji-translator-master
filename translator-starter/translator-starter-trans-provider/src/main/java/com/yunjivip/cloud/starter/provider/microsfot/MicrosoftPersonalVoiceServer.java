package com.yunjivip.cloud.starter.provider.microsfot;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.*;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSONPath;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.starter.provider.microsfot.config.MicrosoftConfig;
import com.yunjivip.cloud.starter.provider.microsfot.model.MicrosoftVoiceCloneResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;
import java.util.function.Supplier;

/**
 * 微软个人语音，声音克隆
 * <p>
 * Created by mike on 2025/05/26
 */
@Slf4j
@Component
public class MicrosoftPersonalVoiceServer {

    private static final String LOGGER_PREFIX = "=> 微软【声音克隆】";
    // 声音克隆订阅号
    private static final String apiSubscriptionKey = "XXXXX";
    private static final String region = "XXXX";
    private static final String apiVersion = "2024-02-01-preview";
    // 声音克隆项目ID
    private static final String projectId = "personalVoiceProject";
    // 自定义语音基础url
    private static final String customvoiceUrl = "https://" + region + ".api.cognitive.microsoft.com/customvoice";
    // 创建个人语音项目
    private static final String createProjectUrl = customvoiceUrl + "/projects/{}?api-version=" + apiVersion;
    // 添加用户同意（隐私协议录音上传）创建、查询、删除
    private static final String consentsUrl = customvoiceUrl + "/consents/{}?api-version=" + apiVersion;
    // 从文件创建个人声音（声音训练）创建、查询、删除
    private static final String personalVoicesUrl = customvoiceUrl + "/personalvoices/{}?api-version=" + apiVersion;

    @Autowired
    private MicrosoftConfig microsoftConfig;

    /**
     * 创建个人声音项目
     */
    @PostConstruct
    void createVoiceProject() {
        try (HttpResponse response = HttpUtil.createRequest(Method.PUT, StrUtil.format(createProjectUrl, projectId))
                .contentType(ContentType.JSON.getValue())
                .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                .body(new JSONObject()
                        .fluentPut("kind", "PersonalVoice")
                        .fluentPut("description", "个人声音项目")
                        .toString())
                .timeout(3000)
                .execute()) {
            Assert.isTrue(response.isOk(), response.getStatus() + ": " + response.body());
            log.info("{}创建个人声音项目成功, projectId: {}", LOGGER_PREFIX, projectId);
        } catch (Exception e) {
            log.error("{}创建个人声音项目失败", LOGGER_PREFIX, e);
        }
    }

    /**
     * 添加用户同意（隐私协议录音上传）每个用户只需要上传一次
     *
     * @param voiceTalentName  配音员名称
     * @param locale           声音语言
     * @param voiceId          声音ID
     * @param consentsBytes    隐私协议录音字节流（二选一）
     * @param consentsVoiceUrl 隐私协议录音地址（二选一）
     */
    public void uploadConsents(String voiceTalentName, String locale, String voiceId, byte[] consentsBytes, String consentsVoiceUrl) {
        String companyName = microsoftConfig.getVoiceClone().getCompany();
        File tempFile = null;
        try {
            // 1、准备隐私协议文件
            if (consentsBytes != null) {
                tempFile = FileUtil.writeBytes(consentsBytes, new File(FileUtil.getTmpDirPath(), SnowFlake.nextStrId() + ".wav"));
            } else {
                tempFile = HttpUtil.downloadFileFromUrl(consentsVoiceUrl, FileUtil.getTmpDir());
            }
            // 2、上传隐私协议录音
            try (HttpResponse response = HttpUtil.createPost(StrUtil.format(consentsUrl, voiceId))
                    .contentType(ContentType.MULTIPART.getValue())
                    .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                    .form("projectId", projectId)
                    .form("companyName", companyName)
                    .form("description", "Personal Voice")
                    .form("voiceTalentName", voiceTalentName)
                    .form("audiodata", tempFile)
                    .form("locale", locale)
                    .timeout(10000)
                    .execute()) {
                assertRequestOk(response);
                log.info("{}隐私协议录音上传成功, voiceId: {}, response: {}", LOGGER_PREFIX, voiceId, response.body());

                // 查询启动状态
                waitForStatusResult(() -> {
                    try (HttpResponse consentsResponse = HttpUtil.createGet(StrUtil.format(consentsUrl, voiceId))
                            .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                            .timeout(3000)
                            .execute()) {
                        return JSON.parseObject(consentsResponse.body());
                    }
                });

                // 3、发起信任确认信息
                waitForStatusResult(() -> {
                    String operationId = response.header("Operation-Id");
                    String operationLocation = response.header("Operation-Location");
                    try (HttpResponse confirmResponse = HttpUtil.createGet(operationLocation)
                            .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                            .header("Operation-Id", operationId)
                            .timeout(3000)
                            .execute()) {
                        if (confirmResponse.isOk()) {
                            log.info("{}同意后进行信任, 确认成功。 voiceId: {}, response: {}", LOGGER_PREFIX, voiceId, confirmResponse.body());
                        }
                        return JSON.parseObject(confirmResponse.body());
                    }
                });
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("{}隐私协议录音上传失败, voiceTalentName: {}, locale: {}, voiceId: {}, consentsVoiceUrl: {}",
                    LOGGER_PREFIX, voiceTalentName, locale, voiceId, consentsVoiceUrl, e);
            throw new BusinessException(ResponseStatus.VOICE_CLONE_FAIL);
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 上传声音训练文件
     *
     * @param voiceId  声音ID
     * @param voiceUrl 训练声音文件地址
     */
    public MicrosoftVoiceCloneResponse uploadTrainingVoices(String voiceId, String voiceUrl) {
        File tempFile = null;
        try {
            // 1、下载文件
            tempFile = HttpUtil.downloadFileFromUrl(voiceUrl, FileUtil.getTmpDir());
            // 2、上传声音训练文件
            try (HttpResponse response = HttpUtil.createPost(StrUtil.format(personalVoicesUrl, voiceId))
                    .contentType(ContentType.MULTIPART.getValue())
                    .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                    .form("projectId", projectId)
                    .form("consentId", voiceId)
                    .form("audiodata", tempFile)
                    .timeout(10000)
                    .execute()) {
                assertRequestOk(response);
                log.info("{}上传克隆训练声音文件成功, voiceId: {}, response: {}", LOGGER_PREFIX, voiceId, response.body());

                JSONObject trainResult = waitForStatusResult(() -> {
                    try (HttpResponse trainResponse = HttpUtil.createGet(StrUtil.format(personalVoicesUrl, voiceId))
                            .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                            .timeout(3000)
                            .execute()) {
                        return JSON.parseObject(trainResponse.body());
                    } catch (BusinessException e) {
                        throw e;
                    } catch (Exception e) {
                        log.error("{}查询训练结果失败, voiceId: {}", LOGGER_PREFIX, e);
                        throw new BusinessException(ResponseStatus.VOICE_TRAIN_FAIL);
                    }
                });
                log.info("{}声音克隆训练结果, voiceId: {}, trainResult: {}", LOGGER_PREFIX, voiceId, trainResult);
                MicrosoftVoiceCloneResponse voiceCloneResponse = new MicrosoftVoiceCloneResponse()
                        .setVoiceId(voiceId)
                        .setStatus(trainResult.getString("status"));
                if (StrUtil.equals(voiceCloneResponse.getStatus(), "Succeeded")) {
                    return voiceCloneResponse.setSpeakerProfileId(trainResult.getString("speakerProfileId"));
                } else {
                    return voiceCloneResponse.setErrorMsg((String) JSONPath.eval(trainResult, "$.properties.failureReason"));
                }
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("{}声音训练失败, voiceId: {}, voiceUrl: {}",
                    LOGGER_PREFIX, voiceId, voiceUrl, e);
            throw new BusinessException(ResponseStatus.VOICE_CLONE_FAIL);
        } finally {
            FileUtil.del(tempFile);
        }
    }

    /**
     * 删除个人同意声明
     *
     * @param voiceId 声音ID
     */
    public void deleteConsents(String voiceId) {
        try (HttpResponse response = HttpUtil.createRequest(Method.DELETE, StrUtil.format(consentsUrl, voiceId))
                .contentType(ContentType.JSON.getValue())
                .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                .timeout(3000)
                .execute()) {
            assertRequestOk(response);
            log.info("{}删除同意声明成功: {}", LOGGER_PREFIX, voiceId);
        }
    }

    /**
     * 删除个人语音
     *
     * @param voiceId 声音ID
     */
    public void deletePersonalVoice(String voiceId) {
        try (HttpResponse response = HttpUtil.createRequest(Method.DELETE, StrUtil.format(personalVoicesUrl, voiceId))
                .contentType(ContentType.JSON.getValue())
                .header("Ocp-Apim-Subscription-Key", apiSubscriptionKey)
                .timeout(3000)
                .execute()) {
            assertRequestOk(response);
            log.info("{}删除语音成功: {}", LOGGER_PREFIX, voiceId);
        }
    }

    private void assertRequestOk(HttpResponse response) {
        if (!response.isOk()) {
            HttpConnection connection = BeanUtil.getProperty(response, "httpConnection");
            log.error("{}url: {}, httpStatus: {}, response: {}", LOGGER_PREFIX, connection.getUrl(), response.getStatus(), response.body());
            throw new BusinessException(ResponseStatus.SERVICE_UNAVAILABLE);
        }
    }

    private JSONObject waitForStatusResult(Supplier<JSONObject> waitForStatusFunction) {
        int maxQueries = 20; // 最大查询次数
        int current = 1;
        JSONObject result;
        do {
            if (current != 1) {
                ThreadUtil.sleep(500);
            }
            current++;
            result = waitForStatusFunction.get();
        } while (current <= maxQueries && !(StrUtil.equals(result.getString("status"), "Succeeded")
                || StrUtil.equals(result.getString("status"), "Failed")));
        return result;
    }
}
