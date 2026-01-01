package com.yunjivip.cloud.api.controller;

import cn.hutool.core.collection.CollUtil;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ListObjectsRequest;
import com.aliyun.oss.model.OSSObjectSummary;
import com.aliyun.oss.model.ObjectListing;
import com.yunjivip.cloud.core.config.OssConfig;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/api/file")
public class FileController {

    @Autowired
    private OSSClient ossClient;


    /**
     * 用来拿到 bucket 名称
     */
    @Autowired
    private OssConfig ossConfig;


    @PostMapping(value = "/upload")
    public Mono<Response<Map<String, String>>> uploadFile(
            @RequestPart(value = "file", required = false) Mono<FilePart> filePartMono) {

        return filePartMono
                .flatMap(filePart -> {
                    // 1. 准备扩展名和随机文件名
                    String ext = "." + FilenameUtils.getExtension(filePart.filename());
                    String randomName = UUID.randomUUID().toString() + ext;
                    String ossKey = "static/" + UUID.randomUUID() + ext;
                    // 2. 枚举里定义的基础目录，例如 "southern-hospital/"
                    String baseFolder = OSSFolderEnum.SOUTHERN_HOSPITAL_STATIC.getFolder();

                    // 3. 拼出最终存储的 key："southern-hospital/static/{UUID}.png"
                    String fullKey = "static/" + randomName;
                    // 2. 创建临时文件
                    return Mono.fromCallable(() -> Files.createTempFile("upload-", ext))
                            .flatMap(tempPath ->
                                    filePart.transferTo(tempPath)
                                            .then(Mono.fromCallable(() -> {
                                                try (InputStream is = Files.newInputStream(tempPath)) {
                                                    ossClient.put(OSSFolderEnum.SOUTHERN_HOSPITAL_STATIC, ossKey, is, (int) Files.size(tempPath), ext);
                                                }
                                                //  删除临时文件
                                                Files.deleteIfExists(tempPath);

                                                String url = ossClient.getUploadUrl(OSSFolderEnum.SOUTHERN_HOSPITAL_STATIC, fullKey);
                                                Map<String, String> data = new HashMap<>();
                                                data.put("ossKey", fullKey);
                                                data.put("ossUrl", url);
                                                return Response.<Map<String, String>>ok(data);

                                            }))
                            );
                })
                .switchIfEmpty(Mono.just(Response.fail(ResponseStatus.INVALID_PARAM, "上传文件不能为空")))
                .onErrorResume(throwable -> {
                    log.error("文件上传失败", throwable);
                    return Mono.just(Response.fail(ResponseStatus.FILE_UPLOAD_FAILE, "文件上传失败"));
                });
    }


    /**
     * 查询单个文件
     *
     * @param key
     * @param ttlMinutes
     * @return
     */
    @GetMapping("/file")
    public Mono<Response<Map<String, Object>>> getFile(
            @RequestParam String key,
            @RequestParam(defaultValue = "30") int ttlMinutes) {
        boolean exists = ossClient.exist(key);
        if (!exists) {
            return Mono.just(Response.fail(ResponseStatus.FILE_NOT_FOUND, "文件不存在"));
        }
        String url = ossClient.url(
                OSSUrlGetRequestParams.builder()
                        .key(key)
                        .time(ttlMinutes)
                        .build()
        );
        Map<String, Object> data = new HashMap<>();
        data.put("key", key);
        data.put("exists", true);
        data.put("url", url);
        return Mono.just(Response.ok(data));
    }

    /**
     * 查询指定目录下的所有文件
     *
     * @param prefix     OSS 上的目录前缀，例如 "static/images/"
     * @return 文件列表，每项包含 key、url 和其他元信息
     */
    @GetMapping("/files")
    public Mono<Response<List<Map<String, Object>>>> listFiles(
            @RequestParam String prefix) {

        // 1. 列出前缀下所有对象 key
        List<String> keys = ossClient.listObjects(prefix);
        if (CollUtil.isEmpty(keys)) {
            // 目录为空或不存在
            return Mono.just(Response.ok(Collections.emptyList()));
        }

        // 2. 为每个 key 生成带时效的访问 URL，并组装元数据
        List<Map<String, Object>> results = keys.stream().map(key -> {
            String url = ossClient.url(
                    OSSUrlGetRequestParams.builder()
                            .key(key)
                            .build()
            );
            Map<String, Object> info = new HashMap<>();
            info.put("key", key);
            info.put("url", url);
            return info;
        }).collect(Collectors.toList());

        // 3. 返回结果
        return Mono.just(Response.ok(results));
    }



    /**
     * 删除单个文件
     *
     * @param key
     * @return
     */
    @DeleteMapping("/file")
    public Mono<Response<Void>> deleteFile(
            @RequestParam String key
    ) {
        ossClient.delete(key);
        return Mono.just(Response.ok());
    }

    /**
     * 根据前缀（文件夹）列出对象Key列表
     */
    @GetMapping("/objects")
    public ResponseEntity<List<String>> listByPrefix(
            @RequestParam("prefix") String prefix,
            @RequestParam(name = "shutdown", defaultValue = "false") boolean shutdown) {
        List<String> keys = ossClient.listObjects(prefix);
        return ResponseEntity.ok(keys);
    }

    /**
     * 根据枚举文件夹列出对象Key列表
     */
    @GetMapping("/objects/listByFolder")
    public ResponseEntity<List<String>> listByFolder(
            @RequestParam("folder") OSSFolderEnum folder,
            @RequestParam(name = "shutdown", defaultValue = "false") boolean shutdown) {
        List<String> keys = ossClient.listObjects(folder);
        return ResponseEntity.ok(keys);
    }

    /**
     * 列出指定枚举文件夹下的所有对象 Key 列表
     *
     * @param folder 枚举类型文件夹
     * @return 对象 Key 的列表
     */
    @GetMapping("/objects/listObjectsByFolder")
    public ResponseEntity<List<String>> listObjectsByFolder(
            @RequestParam("folder") OSSFolderEnum folder) {
        List<String> keys = ossClient.listObjects(folder);
        return ResponseEntity.ok(keys);
    }
}
