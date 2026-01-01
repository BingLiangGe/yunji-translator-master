package com.yunjivip.cloud.dubbo.vo;

import com.yunjivip.cloud.core.utils.EmptyUtils;
import lombok.Data;

import java.io.Serializable;

/**
 * @Description: 删除拍照翻译/批量删除
 * @Author: PX
 * @Date: 2021/9/25 16:24
 */
@Data
public class CloudPhotoTransDelVO implements Serializable {
    /**
     * 拍照翻译记录id
     */
    private Long id;
    /**
     * 拍照翻译文件名称
     */
    private String name;
    /**
     * 文件URL
     */
    private String fileUrl;
    /**
     * 文件大小byte
     */
    private Long fileSize;
    /**
     * 三方用户唯一标识
     */
    private String userId;
    /**
     * appid
     */
    private Long appId;
    /**
     * 网盘文件同步表的id
     */
    private Long syncId;

    /**
     * xml文件地址
     */
    private String xmlUrl;

    /**
     * xml文件大小：byte
     */
    private Long xmlSize;

    public void setXmlSize(Long xmlSize) {
        this.xmlSize = xmlSize;
        if(EmptyUtils.isEmpty(xmlSize)){
            this.xmlSize = 0L;
        }else {
            this.xmlSize = xmlSize;
        }
    }
}
