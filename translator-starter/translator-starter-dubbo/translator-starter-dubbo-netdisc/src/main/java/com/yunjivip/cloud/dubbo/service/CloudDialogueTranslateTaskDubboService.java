package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

public interface CloudDialogueTranslateTaskDubboService {

    /**
     * 同步对话翻译记录
     * @param translateTaskSyncDTO
     * @return
     */
    FileSyncReturnVO sync(CloudDialogueTranslateTaskSyncDTO translateTaskSyncDTO);

    /**
     * 分页查询用户的对话翻译
     * @param translateTaskPageDTO
     * @return
     */
    Response<PageVo<CloudDialogueTranslateTaskPageVO>> page(CloudDialogueTranslateTaskPageDTO translateTaskPageDTO);

    /**
     * 修改对话翻译记录名
     *
     * @param syncRecordRenameDTO
     * @return
     */
    Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO);

    /**
     * 批量删除对话翻译
     *
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 修改对话翻译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    Response<Boolean> updateSyncId(Long syncId, Long id);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudDialogueTranslateTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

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
    boolean checkNewName(Long id, String userId, Long appId, String newName);
}
