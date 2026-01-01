package com.yunjivip.cloud.dubbo.service;

import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordDelDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSimultaneousInterpretationPageDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSimultaneousInterpretationSyncDTO;
import com.yunjivip.cloud.dubbo.dto.CloudSyncRecordRenameDTO;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;

import java.util.List;

/**
 * @Description: 同声传译网盘服务
 * @Author: PX
 * @Date: 2021/9/18 14:08
 */
public interface CloudSimultaneousInterpretationDubboService {
    /**
     * 同步同声传译数据
     * @param simultaneousInterpretationDTO
     * @return
     */
    FileSyncReturnVO sync(CloudSimultaneousInterpretationSyncDTO simultaneousInterpretationDTO);

    /**
     * 修改同声传译记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO);

    /**
     * 分页查询用户同声传译列表
     * @param simultaneousInterpretationPageDTO
     * @return
     */
    Response<PageVo<CloudSimultaneousInterpretationPageVO>> page(CloudSimultaneousInterpretationPageDTO simultaneousInterpretationPageDTO);

    /**
     * 删除同声传译/批量删除（删除整个对话会把对话的子集一并删除）
     * @param syncRecordDelDTO
     * @return
     */
    boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO);

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    List<CloudSimultaneousInterpretationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList);

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    boolean syncCheck(String userId, Long appId, String name);

    /**
     * 修改同声传译表中的网盘同步记录id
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
     * 校验修改的文件名称是否已存在
     * @param id
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    boolean checkRename(Long id, String userId, Long appId, String newName);
}
