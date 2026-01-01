package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudTextTranslation;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.admin.service.CloudTextTranslationService;
import com.yunjivip.cloud.admin.service.CloudUserCapacityService;
import com.yunjivip.cloud.admin.service.CloudUserService;
import com.yunjivip.cloud.admin.service.trans.TransDeviceService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.constants.CloudFileSyncConstant;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.service.CloudTextTranslationDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudTextTranslationDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudTextTranslationPageVO;
import com.yunjivip.cloud.dubbo.vo.FileSyncReturnVO;
import com.yunjivip.cloud.dubbo.vo.TransDeviceVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文本翻译网盘服务实现
 */
@Slf4j
@DubboService
public class CloudTextTranslationDubboServiceImpl implements CloudTextTranslationDubboService {
    @Autowired
    private CloudTextTranslationService textTranslationService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    @Override
    public boolean syncCheck(String userId, Long appId, String name) {
        return textTranslationService.count(Wrappers.<CloudTextTranslation>lambdaQuery().eq(CloudTextTranslation::getUserId, userId)
                .eq(CloudTextTranslation::getAppId, appId).eq(CloudTextTranslation::getName, name)) > 0;
    }

    /**
     * 同步文本翻译数据
     * @param textTranslationSyncDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudTextTranslationSyncDTO textTranslationSyncDTO) {
        String userId = textTranslationSyncDTO.getUserId();
        String name = textTranslationSyncDTO.getName();
        Long fileSize = textTranslationSyncDTO.getFileSize();
        Long appId = textTranslationSyncDTO.getAppId();
        String deviceTag = textTranslationSyncDTO.getDeviceTag();
        CloudTextTranslation textTranslation = CloudTextTranslation.builder()
                .id(textTranslationSyncDTO.getId() == null ? SnowFlake.nextId() : textTranslationSyncDTO.getId())
                .name(name).langId(textTranslationSyncDTO.getLangId()).toLangId(textTranslationSyncDTO.getToLangId())
                .fileSize(fileSize).fileUrl(textTranslationSyncDTO.getFileUrl()).format(textTranslationSyncDTO.getFormat())
                .toFileSize(textTranslationSyncDTO.getToFileSize()).toFileUrl(textTranslationSyncDTO.getToFileUrl())
                .addTime(LocalDateTime.now()).createTime(textTranslationSyncDTO.getCreateTime()).userId(userId)
                .localTime(textTranslationSyncDTO.getLocalTime()).identifier(textTranslationSyncDTO.getIdentifier())
                .appId(appId).appName(textTranslationSyncDTO.getAppName()).deviceTag(deviceTag)
                .spare(textTranslationSyncDTO.getSpare()).attach(textTranslationSyncDTO.getAttach()).build();
        if (StringUtils.isNotBlank(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 文本翻译文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                textTranslation.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = textTranslationService.save(textTranslation);
        if (!result) {
            log.error("用户id：{}，同步文本翻译文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步文本翻译文件失败");
        }
        fileSize = fileSize + textTranslationSyncDTO.getToFileSize();
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步文本翻译文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.TEXT_TRANSLATION).type(CloudFileSyncConstant.Type.FUNCTION)
                .name(name).fileUrl(textTranslationSyncDTO.getFileUrl()).format(textTranslationSyncDTO.getFormat())
                .fromLangId(textTranslationSyncDTO.getLangId()).toLangId(textTranslationSyncDTO.getToLangId())
                .fileType(CloudFileSyncConstant.FileType.DOCUMENT).createTime(textTranslationSyncDTO.getCreateTime())
                .toFileSize(textTranslationSyncDTO.getToFileSize()).toFileUrl(textTranslation.getToFileUrl()).userId(userId)
                .fileSize(textTranslationSyncDTO.getFileSize()).identifier(textTranslationSyncDTO.getIdentifier()).deviceTag(deviceTag)
                .appId(appId).appName(textTranslationSyncDTO.getAppName()).deviceType(textTranslation.getDeviceType())
                .spare(textTranslationSyncDTO.getSpare()).attach(textTranslationSyncDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步文本翻译文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(textTranslation.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 修改文本翻译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = textTranslationService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改文本翻译表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
        }
        return Response.ok(result);
    }

    /**
     * 校验用户的记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    @Override
    public boolean checkRecordExist(Long id, String userId, Long appId) {
        return textTranslationService.count(Wrappers.<CloudTextTranslation>lambdaQuery().eq(CloudTextTranslation::getId, id)
                .eq(CloudTextTranslation::getUserId, userId).eq(CloudTextTranslation::getAppId, appId)) > 0;
    }

    /**
     * 修改用户文本翻译文件名称
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        Long id = syncRecordRenameDTO.getId();
        String newName = syncRecordRenameDTO.getNewName();
        CloudTextTranslation textTranslation = CloudTextTranslation.builder().id(id)
                .name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = textTranslationService.updateById(textTranslation);
        if (!result) {
            log.error("修改文本翻译id：{}, 文件名改为：{}，失败", id, newName);
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        return Response.ok(result);
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudTextTranslationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return textTranslationService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 删除/批量删除文本翻译记录
     * @param syncRecordDelDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO) {
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        String userId = syncRecordDelDTO.getUserId();
        Long appId = syncRecordDelDTO.getAppId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        List<Long> syncIdList = textTranslationService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = textTranslationService.remove(Wrappers.<CloudTextTranslation>lambdaQuery().eq(CloudTextTranslation::getUserId, userId)
                .eq(CloudTextTranslation::getAppId, appId).in(CloudTextTranslation::getId, delIdList));
        if (!rmBool) {
            log.error("删除文本翻译记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除文本翻译记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除文本翻译文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }

    /**
     * 分页查询用户文本翻译记录
     * @param textTranslationPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudTextTranslationPageVO>> page(CloudTextTranslationPageDTO textTranslationPageDTO) {
        LambdaQueryWrapper<CloudTextTranslation> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudTextTranslation::getUserId, textTranslationPageDTO.getUserId());
        sql.eq(CloudTextTranslation::getAppId, textTranslationPageDTO.getAppId());
        if (StringUtils.isNotBlank(textTranslationPageDTO.getKeyword())) {
            sql.like(CloudTextTranslation::getName, textTranslationPageDTO.getKeyword());
        }
        switch (textTranslationPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(textTranslationPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTextTranslation::getAddTime);
                } else {
                    sql.orderByDesc(CloudTextTranslation::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(textTranslationPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTextTranslation::getFileSize);
                } else {
                    sql.orderByDesc(CloudTextTranslation::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudTextTranslation::getAddTime);
        }
        IPage<CloudTextTranslationPageVO> page = textTranslationService.page(new Page<>(textTranslationPageDTO.getPage(), textTranslationPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudTextTranslationPageVO vo = new CloudTextTranslationPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudTextTranslationPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setTotal(page.getTotal());
        pageVo.setRecords(page.getRecords());
        return Response.ok(pageVo);
    }

    /**
     * 校验修改的文件名称是否已存在
     * @param id
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    @Override
    public boolean checkNameExist(Long id, String userId, Long appId, String newName) {
        return textTranslationService.count(Wrappers.<CloudTextTranslation>lambdaQuery()
                .eq(CloudTextTranslation::getUserId, userId).eq(CloudTextTranslation::getAppId, appId)
                .eq(CloudTextTranslation::getName, newName).ne(CloudTextTranslation::getId, id)) > 0;
    }

}
