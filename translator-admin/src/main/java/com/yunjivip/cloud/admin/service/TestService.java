package com.yunjivip.cloud.admin.service;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.yunjivip.cloud.admin.model.vo.DeviceInStorageVO;

/**
 * @author snh
 * @description: TODO
 * @date 2022/1/19
 */
public interface TestService {

    /**
     * 百度TT语言支持测试
     * @param text
     * @return
     */
    JSONArray baiduLanguageTest(String text);

    /**
     * 小牛TT语言支持测试
     * @param text
     * @return
     */
    JSONArray niuLanguageTest(String text);

    /**
     * 微软TT语言支持测试
     * @param text
     * @return
     */
    JSONArray microsoftLanguageTest(String text);

    /**
     * googleTT语言支持测试
     * @param text
     * @return
     */
    JSONArray googleLanguageTest(String text);

    /**
     * 新译TT语言支持测试
     * @param text
     * @return
     */
    JSONArray newTranxLanguageTest(String text);


    /**
     * 设备入库或渠道更新处理方法
     *  - 如果设备（通过 deviceTag 唯一标识）在数据库中不存在，则进行入库操作；
     *  - 如果设备已存在，则更新其所属渠道信息（regionId）；

     */
    JSONArray upsertDeviceChannel(DeviceInStorageVO vo);


    /**
     * 获取App应用信息
     * @return
     */
    JSONArray getCloudAppInfo();

    /**
     * 重置离线授权证书
     */
    void resetOfflineCert(String tag);
}
