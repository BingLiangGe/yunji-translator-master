package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordDelDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordRenameDTO;
import com.yunjivip.cloud.dubbo.dto.CloudTransFileSyncDTO;
import com.yunjivip.cloud.dubbo.dto.CloudTransFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

/**
 * @author snh
 * @description: TODO
 * @date 2021/8/25
 */
public interface CloudTransFileSyncDubboService {

    /**
     * 分页查询指定各模块中同步文件记录列表
     * @param transFileSyncPageDTO
     * @return
     */
    Response<PageVo<CloudTransFileSyncPageVO>> page(CloudTransFileSyncPageDTO transFileSyncPageDTO);

    /**
     * 校验同步的文件名称是否已存在
     * @param model
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(Integer model, String userId, Long appId, String name);

    /**
     * 各个模块导出文件同步的通用接口
     * @param transFileSyncDTO
     * @return
     */
    FileSyncReturnVO sync(CloudTransFileSyncDTO transFileSyncDTO);

    /**
     * 修改导出翻译文件同步表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    Response<Boolean> updateSyncId(Long syncId, Long id);

    /**
     * 查询用户的模块同步记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    Integer getModelById(Long id, String userId, Long appId);

    /**
     * 校验修改的文件名称是否已存在
     * @param id
     * @param model
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    boolean checkRename(Long id, Integer model, String userId, Long appId, String newName);

    /**
     * 修改导出翻译同步记录文件名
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
    List<CloudTransFileSyncDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 删除/批量删除导出翻译文件同步记录
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);
}
