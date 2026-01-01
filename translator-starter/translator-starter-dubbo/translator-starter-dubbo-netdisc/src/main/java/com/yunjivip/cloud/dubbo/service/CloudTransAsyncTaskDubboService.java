package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.vo.AsyncTaskSyncReturnVO;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncTaskPageVO;
import com.yunjivip.cloud.dubbo.vo.CloudTransAsyncSubTaskPageVO;

import java.util.List;

/**
 * 录音转写
 *
 * @author cyr
 * @date 2021/8/10
 */
public interface CloudTransAsyncTaskDubboService {

    /**
     * 分页查询用户录音转写同步记录列表
     * @param asyncTaskPageDTO
     */
    Response<PageVo<CloudTransAsyncTaskPageVO>> page(CloudTransAsyncTaskPageDTO asyncTaskPageDTO);

    /**
     * 分页查询用户录音转写子任务列表
     * @param asyncSubPageDTO
     * @return
     */
    Response<PageVo<CloudTransAsyncSubTaskPageVO>> getSubTaskPageList(TransAsyncSubPageDTO asyncSubPageDTO);

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 同步用户录音转写文件
     * @param transAsyncTaskSyncDTO
     * @return
     */
    AsyncTaskSyncReturnVO sync(CloudTransAsyncTaskSyncDTO transAsyncTaskSyncDTO);

    /**
     * 修改同步录音转写和子任务表中的网盘同步记录id
     * @param taskSyncReturnVO
     * @return
     */
    Response<Boolean> updateSyncIds(AsyncTaskSyncReturnVO taskSyncReturnVO);

    /**
     * 校验用户的记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    boolean checkRecordExist(Long id, String userId, Long appId);

    /**
     * 校验修改的文件名称是否已存在
     * @param id
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    boolean checkNameExist(Long id, String userId, Long appId, String newName);

    /**
     * 修改用户录音转写记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 根据记录id集合查询录音转写子任务集合
     * @param delIdList
     * @return
     */
    List<CloudTransAsyncTaskDelVO> getSubTasksByIds(List<Long> delIdList);

    /**
     * 删除/批量删除用户录音转写记录
     * @param syncRecordDelDTO
     * @param syncIdList
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO, List<Long> syncIdList, List<CloudTransAsyncTaskDelVO> subTaskDelVOList);
}