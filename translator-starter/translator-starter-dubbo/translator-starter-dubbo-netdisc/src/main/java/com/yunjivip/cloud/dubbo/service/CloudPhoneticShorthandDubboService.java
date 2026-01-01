package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.CloudPhoneticShorthandPageDTO;
import com.yunjivip.cloud.dubbo.dto.CloudPhoneticShorthandSyncDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordDelDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordRenameDTO;
import com.yunjivip.cloud.dubbo.vo.CloudPhoneticShorthandDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudPhoneticShorthandPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

public interface CloudPhoneticShorthandDubboService {

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 同步语音速记
     * @param phoneticShorthandSyncDTO
     * @return
     */
    FileSyncReturnVO sync(CloudPhoneticShorthandSyncDTO phoneticShorthandSyncDTO);

    /**
     * 修改语音速记表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    Response<Boolean> updateSyncId(Long syncId, Long id);

    /**
     * 校验用户的记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    boolean checkRecordExist(Long id, String userId, Long appId);

    /**
     * 修改语音速记记录文件名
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
    List<CloudPhoneticShorthandDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 删除语音速记/批量删除
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);

    /**
     * 分页查询用户语音速记列表
     * @param phoneticShorthandPageDTO
     * @return
     */
    Response<PageVo<CloudPhoneticShorthandPageVO>> getPageList(CloudPhoneticShorthandPageDTO phoneticShorthandPageDTO);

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
