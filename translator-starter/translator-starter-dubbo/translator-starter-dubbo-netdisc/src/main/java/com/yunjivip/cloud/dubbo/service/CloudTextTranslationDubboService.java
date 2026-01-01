package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordDelDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordRenameDTO;
import com.yunjivip.cloud.dubbo.dto.CloudTextTranslationPageDTO;
import com.yunjivip.cloud.dubbo.dto.CloudTextTranslationSyncDTO;
import com.yunjivip.cloud.dubbo.vo.CloudTextTranslationDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudTextTranslationPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

public interface CloudTextTranslationDubboService {

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 同步文本翻译数据
     * @param textTranslationSyncDTO
     * @return
     */
    FileSyncReturnVO sync(CloudTextTranslationSyncDTO textTranslationSyncDTO);

    /**
     * 修改文本翻译表中的网盘同步记录id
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
     * 修改用户文本翻译文件名称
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
    List<CloudTextTranslationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 删除/批量删除文本翻译记录
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);

    /**
     * 分页查询用户文本翻译记录
     * @param textTranslationPageDTO
     * @return
     */
    Response<PageVo<CloudTextTranslationPageVO>> page(CloudTextTranslationPageDTO textTranslationPageDTO);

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
