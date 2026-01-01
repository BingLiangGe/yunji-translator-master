package com.yunjivip.cloud.dubbo.service.business;

import com.yunjivip.cloud.core.enums.AsyncTransferStatusEnum;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransVO;
import com.yunjivip.cloud.dubbo.vo.trans.AsyncTransferResultVO;

import java.util.List;

/**
 * 录音转写service
 *
 * @author: zsl
 * @date: 2021-07-19
 */
public interface AsyncTransferService  {

    /**
     * 创建转写任务
     * @param ossFile
     * @param fromId
     * @param toId
     * @return
     */
    String createTask(String userId,String ossFile,String fileName, Integer fromId, Integer toId,String appId);

    /**
     * 查询订单
     */
    AsyncTransVO getByOrderNo(String orderNo);

    /**
     * 创建转写任务
     * @param ossFile
     * @param fromId
     * @param toId
     * @return
     */
    String createSubTask(String ossFile, Integer fromId, Integer toId);

    /**
     * 更新订单
     * @param orderNo
     * @return
     */
    void updateTask(String orderNo, AsyncTransferStatusEnum status, String sourceOssUrl, String targetOssUrl, String msg);

    /**
     * 查询订单
     * @param orderNo
     * @return
     */
    Response<AsyncTransferResultVO> queryOrder(String orderNo);

    /**
     * 查询订单- 批量
     * @param orderNos
     * @return
     */
    List<AsyncTransferResultVO> queryOrders(String[] orderNos);

    /**
     * 查询订单
     * @param orderNo
     * @return
     */
    AsyncTransferResultVO queryByOrderNo(String orderNo);

    /**
     * 删除订单
     * @param orderNo
     */
    void del(String orderNo);

    /**
     * 查询创建时间 > 5 分钟，并且 < 1小时的正处于初始化的任务
     * @return
     */
    List<AsyncTransVO> queryNotTransferTask();
}
