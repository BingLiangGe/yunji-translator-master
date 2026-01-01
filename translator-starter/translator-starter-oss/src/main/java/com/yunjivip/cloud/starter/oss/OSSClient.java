package com.yunjivip.cloud.starter.oss;

import com.aliyun.oss.HttpMethod;
import com.aliyun.oss.OSS;
import com.aliyun.oss.model.*;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.auth.sts.AssumeRoleRequest;
import com.aliyuncs.auth.sts.AssumeRoleResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import com.yunjivip.cloud.core.config.OssConfig;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.starter.oss.constants.AliYunConstants;
import com.yunjivip.cloud.starter.oss.enums.OSSBucketEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSCloudFolderEnum;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import com.yunjivip.cloud.starter.oss.sts.StsRequest;
import com.yunjivip.cloud.starter.oss.sts.StsResponse;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.cloud.util.ProxyUtils;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 请在执行完操作之后，使用shutDown()关闭该次实例的OSS流。
 * 如是获取URL 或者认证token等操作。则无需调用shutDown()
 *
 * @Title: OSSClient服务类
 * @Author: X-TAN
 * @Date: 2020/6/1 13:34
 */
@Slf4j
public class OSSClient {
    /**
     * 阿里云的ossClient
     */
    private final OSS ossClient;
    /**
     * oss 配置
     **/
    private final OssConfig config;

    private final ReentrantLock lock = new ReentrantLock();

    //私有化构造，防止外部实例生成
    protected OSSClient(OssConfig config) {
        //创建阿里云OSS连接
        OSS ossClient = new com.aliyun.oss.OSSClientBuilder().build(config.getEndpoint(), config.getAccessKeyId(), config.getAccessKeySecret());
        //判断Bucket是否存在，不存在会去创建一个Bucket
        createBucket(ossClient, config.getBucket());
        this.ossClient = ossClient;
        this.config = config;
        log.info("OSS实例初始化成功。。。bucket: {}, region: {}", config.getBucket(), config.getRegion());
    }

    /**
     * 动态设置连接配置参数
     *
     * @return
     */
    public static OSSClientBuilder Builder() {
        return new OSSClientBuilder();
    }

    /**
     * 获取默认的连接配置
     *
     * @param bucketEnum 仓库名称
     * @return
     */
    public static OSSClient builder(OSSBucketEnum bucketEnum) {
        return new OSSClientBuilder()
                .accessKeyId(AliYunConstants.ACCESS_KEY_ID)
                .accessKeySecret(AliYunConstants.SECRET_ACCESS_KEY)
                .endpoint(AliYunConstants.OSS_ENDPOINT)
                .bucket(bucketEnum)
                .build();
    }

    /**
     * 获取同账号，不同地区的连接配置
     *
     * @param bucketEnum 仓库名称
     * @param endpoint   地区地址
     * @return
     */
    public static OSSClient builder(OSSBucketEnum bucketEnum, String endpoint) {
        return new OSSClientBuilder()
                .accessKeyId(AliYunConstants.ACCESS_KEY_ID)
                .accessKeySecret(AliYunConstants.SECRET_ACCESS_KEY)
                .endpoint(endpoint)
                .bucket(bucketEnum)
                .build();
    }

    /**
     * 获取同账号，不同地区的连接配置
     *
     * @param config oss配置
     * @return
     */
    public static OSSClient builder(OssConfig config) {
        return new OSSClientBuilder(config).build();
    }


    /**
     * 阿里上传OSS sts参数，提供给客户端直接使用
     *
     * @param stsConfig
     * @return
     */
    public static StsResponse ossToken(StsRequest stsConfig) {
        String policy = null;
        try {
            // 构造default profile（参数留空，无需添加region ID）
            IClientProfile profile = DefaultProfile.getProfile("", stsConfig.getOssSecurityKeyId(), stsConfig.getOssSecurityAccessSecret());
            // 用profile构造client
            DefaultAcsClient client = new DefaultAcsClient(profile);
            final AssumeRoleRequest request = new AssumeRoleRequest();
            request.setSysEndpoint(stsConfig.getOssSecurityUrl());
            request.setSysMethod(MethodType.POST);
            request.setRoleArn(stsConfig.getOssSecurityRoleArn());
            request.setRoleSessionName(stsConfig.getOssSecurityRoleSessionName());
            request.setPolicy(policy); // Optional
            final AssumeRoleResponse response = client.getAcsResponse(request);
            StsResponse stsVO = new StsResponse();
            stsVO.setAccessKeyId(response.getCredentials().getAccessKeyId());
            stsVO.setAccessKeySecret(response.getCredentials().getAccessKeySecret());
            stsVO.setSecurityToken(response.getCredentials().getSecurityToken());
            stsVO.setExpiration(response.getCredentials().getExpiration());
            stsVO.setRequestId(response.getRequestId());
            client.shutdown();
            return stsVO;
        } catch (ClientException e) {
            return null;
        }
    }

    /**
     * 是否存在该文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    public Boolean exist(OSSFolderEnum folder, String key) {
        return exist(folder.getFolder() + key);
    }

    /**
     * 是否存在该文件
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    public Boolean exist(String key) {
        lock.lock();
        try {
            return ossClient.doesObjectExist(config.getBucket(), key);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取上传地址
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    public String getUploadUrl(OSSFolderEnum folder, String key) {
        lock.lock();
        com.aliyun.oss.OSSClient client = ProxyUtils.getTargetObject(ossClient);
        try {
            client.setEndpoint(config.getForeignEndpoint());
            // 生成签名URL。
            GeneratePresignedUrlRequest request = new GeneratePresignedUrlRequest(config.getBucket(), folder.getFolder() + key, HttpMethod.PUT);
            // 设置过期时间。
            Date expiration = new Date(System.currentTimeMillis() + 60L * 1000 * 5);
            request.setExpiration(expiration);
            // 设置Content-Type。
            request.setContentType("application/octet-stream");
            // 添加用户自定义元信息。
            request.addUserMetadata("author", "yunji");
            // 生成签名URL（HTTP PUT请求）。
            URL signedUrl = ossClient.generatePresignedUrl(request);
            return signedUrl.toString();
        } finally {
            client.setEndpoint(config.getEndpoint());
            lock.unlock();
        }
    }

    /**
     * 上传文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @param data   需要上传的文件
     * @return
     */
    @SneakyThrows
    public OSSClient put(OSSFolderEnum folder, String key, InputStream data) {
        lock.lock();
        try {
            ossClient.putObject(config.getBucket(), folder.getFolder() + key, data);
            return this;
        } finally {
            lock.unlock();
            data.close();
        }
    }

    /**
     * 上传带有格式的文件
     *
     * @param folder     储存在oss服务器的文件夹
     * @param key        储存在oss服务器的图片唯一标识
     * @param data       需要上传的文件
     * @param extension  扩展名
     * @return 返回oss资源地址
     */
    @SneakyThrows
    public String put(OSSFolderEnum folder, String key, byte[] data, String extension) {
        return put(folder, key, new ByteArrayInputStream(data), data.length, extension);
    }

    /**
     * 上传带有格式的文件
     *
     * @param folder     储存在oss服务器的文件夹
     * @param key        储存在oss服务器的图片唯一标识
     * @param data       需要上传的文件
     * @param dataLength 需要上传的文件的长度
     * @param extension  扩展名
     * @return 返回oss资源地址
     */
    @SneakyThrows
    public String put(OSSFolderEnum folder, String key, InputStream data, int dataLength, String extension) {
        lock.lock();
        try {
            ObjectMetadata meta = new ObjectMetadata();
            meta.setContentType(getExtensionType(extension));
            meta.setContentLength(dataLength);
            //开始上传
            ossClient.putObject(config.getBucket(), folder.getFolder() + key, data, meta);
            return url(OSSUrlGetRequestParams.builder().key(key).folder(folder).build());
        } finally {
            lock.unlock();
            data.close();
        }
    }

    /**
     * 获取文件流
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(OSSCloudFolderEnum folder, String key, ApiAuthEntity auth) {
        String fileKey = String.format("%s%s/%s/%s", folder.getFolder(), auth.getAppId(), auth.getTag(), key);
        return getInputStream(fileKey);
    }

    /**
     * 获取文件流
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(OSSFolderEnum folder, String key) {
        return getInputStream(folder.getFolder() + key);
    }

    /**
     * 获取文件流
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public InputStream getInputStream(String key) {
        lock.lock();
        try {
            return ossClient.getObject(config.getBucket(), key).getObjectContent();
        } finally {
            lock.unlock();
        }
    }

    /**
     * 下载文件
     *
     * @param key          储存在oss服务器的图片唯一标识
     * @param fillFileName 文件全路径名
     * @return
     */
    @SneakyThrows
    public File downloadFile(String key, String fillFileName) {
        lock.lock();
        try {
            DownloadFileRequest request = new DownloadFileRequest(config.getBucket(), key, fillFileName, 1024 * 1024);
            request.setTaskNum(Runtime.getRuntime().availableProcessors());
            ossClient.downloadFile(request);
            return new File(fillFileName);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取文件流
     *
     * @param folder   储存在oss服务器的文件夹
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(OSSFolderEnum folder, String key) {
        return getByteArray(folder.getFolder() + key);
    }

    /**
     * 获取文件流
     *
     * @param key      储存在oss服务器的图片唯一标识
     * @return
     */
    @SneakyThrows
    public byte[] getByteArray(String key) {
        lock.lock();
        try (InputStream objectContent = ossClient.getObject(config.getBucket(), key).getObjectContent()) {
            return IOUtils.toByteArray(objectContent);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 删除文件
     *
     * @param folder 储存在oss服务器的文件夹
     * @param key    储存在oss服务器的图片唯一标识
     * @return
     */
    public OSSClient delete(OSSFolderEnum folder, String key) {
        delete(folder.getFolder() + key);
        return this;
    }

    /**
     * 删除文件
     *
     * @param key 储存在oss服务器的图片唯一标识
     * @return
     */
    public OSSClient delete(String key) {
        lock.lock();
        try {
            ossClient.deleteObject(config.getBucket(), key);
            return this;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 获取带时效的文件地址
     *
     * @return
     */
    public String url(OSSUrlGetRequestParams request) {

        //如果存在文件夹概念，使用文件夹+key的方式进行url获取
        String key = request.getKey();

        if (request.getFolder() != null) key = request.getFolder().getFolder() + key;
        if (null == request.getTime() || 0 == request.getTime()) {
            return String.format("http://%s.%s/%s", config.getBucket(), config.getForeignEndpoint(), key);
        }
        lock.lock();
        com.aliyun.oss.OSSClient client = ProxyUtils.getTargetObject(ossClient);
        try {
            client.setEndpoint(config.getForeignEndpoint());
            // 设置URL过期时间为(time)分钟
            Date expiration = new Date(System.currentTimeMillis() + 1000L * 60 * request.getTime());

            // 生成URL
            URL resultUrl = client.generatePresignedUrl(config.getBucket(), key, expiration, HttpMethod.GET);

            return null == resultUrl ? null : resultUrl.toString();
        } finally {
            client.setEndpoint(config.getEndpoint());
//            if (Boolean.TRUE.equals(request.getShutDown())) shutDown();
            lock.unlock();
        }
    }

    /**
     * 使用完需要释放资源
     */
    void shutDown() {
        ossClient.shutdown();
        log.info("OSS实例销毁。。。bucket: {}, region: {}", config.getBucket(), config.getRegion());
    }

    /**
     * 创建ossBucket仓库
     *
     * @param ossClient
     * @param bucketName
     * @return
     */
    protected static void createBucket(OSS ossClient, String bucketName) {
        //如果该Bucket已经存在，直接返回
        if (ossClient.doesBucketExist(bucketName)) {
            return;
        }
        // 创建CreateBucketRequest对象。
        CreateBucketRequest createBucketRequest = new CreateBucketRequest(bucketName);
        // 如果创建存储空间的同时需要指定存储类型以及数据容灾类型, 可以参考以下代码。
        // 此处以设置存储空间的存储类型为标准存储为例。
        // createBucketRequest.setStorageClass(StorageClass.Standard);
        // 默认情况下，数据容灾类型为本地冗余存储，即DataRedundancyType.LRS。如果需要设置数据容灾类型为同城冗余存储，请替换为DataRedundancyType.ZRS。
        // createBucketRequest.setDataRedundancyType(DataRedundancyType.ZRS)
        // 创建存储空间。
        ossClient.createBucket(createBucketRequest);
    }


    /**
     * 列出指定前缀（文件夹）下所有对象的 Key 列表
     *
     * @param prefix 要列出的对象前缀，例如文件夹路径
     * @return 对象 Key 的列表
     */
    public List<String> listObjects(String prefix) {
        lock.lock();
        try {

            ObjectListing listing = ossClient.listObjects(config.getBucket(), prefix);
            List<String> keys = new ArrayList<>();
            for (OSSObjectSummary summary : listing.getObjectSummaries()) {
                keys.add(summary.getKey());
            }
            return keys;
        } finally {
            lock.unlock();
        }
    }

    /**
     * 列出指定 OSSFolderEnum 对应文件夹下的所有对象 Key 列表
     *
     * @param folder 枚举类型文件夹
     * @return 对象 Key 的列表
     */
    public List<String> listObjects(OSSFolderEnum folder) {
        return listObjects(folder.getFolder());
    }


    /**
     * 文件扩展名类型
     *
     * @param extension
     * @return
     */
    private static String getExtensionType(String extension) {
        switch (extension.toLowerCase()) {
            case ".bmp":
                return "image/bmp";
            case ".gif":
                return "image/gif";
            case ".jpeg":
                return "image/jpeg";
            case ".jpg":
                return "image/jpg";
            case (".png"):
                return "image/png";
            case (".svg"):
                return "image/svg";
            case ".html":
                return "text/html";
            case ".txt":
                return "text/plain";
            case ".xml":
                return "text/xml";
            case ".json":
                return "application/json; charset=UTF-8";
            case ".vsd":
                return "application/vnd.visio";
            case ".mp3":
                return "audio/mp3; charset=UTF-8";
            case ".wav":
                return "audio/wav; charset=UTF-8";
            default:
                return "text/plain; charset=UTF-8";
        }
    }
}
