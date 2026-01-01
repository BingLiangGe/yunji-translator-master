package com.yunjivip.cloud.admin.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yunjivip.cloud.admin.mapper.sync.CloudFileSyncMapper;
import com.yunjivip.cloud.admin.model.sync.CloudFileSync;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.utils.DateUtilsPlus;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncAddDTO;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.dto.UserCloudSyncsDTO;
import com.yunjivip.cloud.dubbo.vo.CloudFileSyncPageVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Description:
 * @Author: PX
 * @Date: 2021/9/24 16:42
 */
@Service
public class CloudFileSyncServiceImpl extends ServiceImpl<CloudFileSyncMapper, CloudFileSync> implements CloudFileSyncService {
    /**
     * 保存网盘文件同步记录
     *
     * @param fileSyncAddDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveSyncRecord(CloudFileSyncAddDTO fileSyncAddDTO) {
        CloudFileSync cloudFileSync = CloudFileSync.builder().id(fileSyncAddDTO.getId())
                .model(fileSyncAddDTO.getModel()).type(fileSyncAddDTO.getType())
                .name(fileSyncAddDTO.getName()).fileUrl(fileSyncAddDTO.getFileUrl())
                .format(fileSyncAddDTO.getFormat()).fromLangId(fileSyncAddDTO.getFromLangId())
                .toLangId(fileSyncAddDTO.getToLangId()).fileSize(fileSyncAddDTO.getFileSize())
                .fileType(fileSyncAddDTO.getFileType()).createTime(fileSyncAddDTO.getCreateTime())
                .addTime(LocalDateTime.now()).userId(fileSyncAddDTO.getUserId())
                .identifier(fileSyncAddDTO.getIdentifier()).appId(fileSyncAddDTO.getAppId())
                .appName(fileSyncAddDTO.getAppName()).deviceTag(fileSyncAddDTO.getDeviceTag())
                .deviceType(fileSyncAddDTO.getDeviceType()).month(DateUtilsPlus.getCurrentMonth())
                .time(fileSyncAddDTO.getTime()).xmlUrl(fileSyncAddDTO.getXmlUrl())
                .xmlSize(fileSyncAddDTO.getXmlSize()).toFileUrl(fileSyncAddDTO.getToFileUrl())
                .toFileSize(fileSyncAddDTO.getToFileSize()).parentTaskId(fileSyncAddDTO.getParentTaskId())
                .voiceUrl(fileSyncAddDTO.getVoiceUrl()).recordTransId(fileSyncAddDTO.getRecordTransId())
                .spare(fileSyncAddDTO.getSpare()).attach(fileSyncAddDTO.getAttach()).build();
        return save(cloudFileSync);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean batchRemoveList(List<Long> syncIdList) {
        return remove(Wrappers.<CloudFileSync>lambdaQuery().in(CloudFileSync::getId, syncIdList));
    }

    /**
     * 根据model获取用户各模块同步记录数量
     *
     * @param userCloudSyncsDTO
     * @param model
     * @return
     */
    @Override
    public Long getSyncCountByModel(UserCloudSyncsDTO userCloudSyncsDTO, Integer model) {
        return baseMapper.getSyncCountByModel(model, userCloudSyncsDTO);
    }

    /**
     * 根据type操作类型获取用户同步记录数量
     *
     * @param userCloudSyncsDTO
     * @param type
     * @return
     */
    @Override
    public Long getExportSyncCount(UserCloudSyncsDTO userCloudSyncsDTO, Integer type) {
        return baseMapper.getSyncCountByType(type, userCloudSyncsDTO);
    }

    /**
     * 分页查询用户网盘文件同步记录列表
     *
     * @param fileSyncPageDTO
     * @return
     */
    @Override
    public PageVo<CloudFileSyncPageVO> getPageList(CloudFileSyncPageDTO fileSyncPageDTO) {
        fileSyncPageDTO.setPage((fileSyncPageDTO.getPage() - 1) * fileSyncPageDTO.getPageSize());
        List<CloudFileSyncPageVO> syncPageVOS = baseMapper.getPageSyncList(fileSyncPageDTO);
        Long count = baseMapper.getSyncListCount(fileSyncPageDTO);
        PageVo pageVo = new PageVo();
        pageVo.setPage(fileSyncPageDTO.getPage() + 1);
        pageVo.setPageSize(fileSyncPageDTO.getPageSize());
        pageVo.setRecords(syncPageVOS);
        pageVo.setTotal(count);
        return pageVo;
    }
}
