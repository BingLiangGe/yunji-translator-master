package com.yunjivip.cloud.api.vo;

import lombok.Data;

@Data
public class GetUploadUrlVO {

    /**
     * oss存储key
     */
    private String ossKey;

    /**
     * 上传地址
     */
    private String uploadUrl;

    /**
     * 公网访问地址
     */
    private String ossUrl;

    public static GetUploadUrlVO builder(String ossKey, String uploadUrl, String ossUrl) {
        GetUploadUrlVO vo = new GetUploadUrlVO();
        vo.setOssKey(ossKey);
        vo.setOssUrl(ossUrl);
        vo.setUploadUrl(uploadUrl);
        return vo;
    }
}
