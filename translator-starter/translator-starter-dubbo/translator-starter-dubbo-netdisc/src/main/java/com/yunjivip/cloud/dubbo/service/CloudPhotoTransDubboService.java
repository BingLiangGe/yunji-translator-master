package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.ApiAuthEntity;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

/**
 * 拍照翻译
 * @author cyr
 * @date 2021/8/9
 */
public interface CloudPhotoTransDubboService {
    /**
     * 分页查询拍照翻译记录列表
     * @param photoTransPageDTO
     */
    Response<PageVo<CloudPhotoTransPageVO>> page(CloudPhotoTransPageDTO photoTransPageDTO);

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 同步拍照翻译
     * @param photoTransSyncDTO
     * @return
     */
    FileSyncReturnVO sync(CloudPhotoTransSyncDTO photoTransSyncDTO);

    /**
     * 修改拍照翻译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    Response<Boolean> updateSyncId(Long syncId, Long id);

    /**
     * 修改拍照翻译文件名
     * @param syncRecordRenameDTO
     * @return
     */
    Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO);

    /**
     * 校验用户的记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    boolean checkRecordExist(Long id, String userId, Long appId);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudPhotoTransDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 删除拍照翻译/批量删除
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);

    /**
     * 校验修改的文件名称是否已存在
     * @param id
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    boolean checkNameExist(Long id, String userId, Long appId, String newName);
}