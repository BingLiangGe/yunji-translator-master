package com.yunjivip.cloud.api.controller;

import com.yunjivip.cloud.api.vo.GetUploadUrlVO;
import com.yunjivip.cloud.core.annotation.ApiAuth;
import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.starter.oss.OSSClient;
import com.yunjivip.cloud.starter.oss.enums.OSSFolderEnum;
import com.yunjivip.cloud.starter.oss.model.OSSUrlGetRequestParams;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件上传控制器
 *
 * @author: X-TAN
 * @date: 2021-06-29 18:06
 */
@RestController
public class UploadFileController {

    @Autowired
    private OSSClient ossClient;

    /**
     * 获取文件上传地址
     *
     * @param business 业务标识
     * @param fileName 文件名称
     * @param auth     当前接口调用者信息
     */
    @GetMapping("/upload-url/{business}/{fileName}")
    public Response<GetUploadUrlVO> getUploadUrl(@PathVariable("business") String business, @PathVariable("fileName") String fileName, @ApiAuth ApiAuthEntity auth) {
        //拼接文件存放的ossKey
//        String key = String.format("%s/%s/%s", StringUtils.isBlank(auth.getAppBizId())?auth.getAppId():auth.getAppBizId(), auth.getTag(), fileName);
        String key=fileName;
        //初始化OSS客户端
        //检查存放的业务文件夹地址是否存在
        OSSFolderEnum folder = OSSFolderEnum.getFolder(business);
        //组装包含存放文件夹名称的最终key
        String ossKey = folder.getFolder() + key;
        //获取文件的上传地址
        String uploadUrl = ossClient.getUploadUrl(folder, key);
        //获取文件的公网访问地址
        String ossUrl = ossClient.url(OSSUrlGetRequestParams.builder().folder(folder).key(key).build());
        //判断ossKey是否有冲突，有冲突返回提供给客户端是否需要覆盖上传的返回结果
        /*if (ossClient.exist(ossKey)) {
            return Response.fail(ResponseStatus.CONFLICT, "请求的文件名称已经存在, 如果需要继续覆盖该文件操作，请继续上传！", GetUploadUrlVO.builder(ossKey, uploadUrl, ossUrl));
        }*/
        //初次上传，返回结果
        return Response.ok(GetUploadUrlVO.builder(ossKey, uploadUrl, ossUrl));
    }
}
