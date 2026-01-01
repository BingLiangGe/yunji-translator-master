package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudDialogueTranslateTask;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudDialogueTranslateTaskService;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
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
import com.yunjivip.cloud.dubbo.service.CloudDialogueTranslateTaskDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudDialogueTranslateTaskPageVO;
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

@Slf4j
@DubboService
public class CloudDialogueTranslateTaskDubboServiceImpl implements CloudDialogueTranslateTaskDubboService {
    @Autowired
    private CloudDialogueTranslateTaskService dialogueTranslateTaskService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 同步对话翻译记录
     *
     * @param translateTaskSyncDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudDialogueTranslateTaskSyncDTO translateTaskSyncDTO) {
        String name = translateTaskSyncDTO.getName();
        Long fileSize = translateTaskSyncDTO.getFileSize();
        Long appId = translateTaskSyncDTO.getAppId();
        String userId = translateTaskSyncDTO.getUserId();
        String deviceTag = translateTaskSyncDTO.getDeviceTag();
        //主对话
        CloudDialogueTranslateTask translateTask = CloudDialogueTranslateTask.builder()
                .id(translateTaskSyncDTO.getId() == null ? SnowFlake.nextId() : translateTaskSyncDTO.getId())
                .name(name).langId(translateTaskSyncDTO.getLangId()).toLangId(translateTaskSyncDTO.getToLangId())
                .fileUrl(translateTaskSyncDTO.getFileUrl()).format(translateTaskSyncDTO.getFormat())
                .fileSize(fileSize).fileDesc(translateTaskSyncDTO.getFileDesc()).fileType(translateTaskSyncDTO.getFileType())
                .addTime(LocalDateTime.now()).createTime(translateTaskSyncDTO.getCreateTime())
                .localTime(translateTaskSyncDTO.getLocalTime()).identifier(translateTaskSyncDTO.getIdentifier())
                .appName(translateTaskSyncDTO.getAppName()).userId(userId).appId(appId).deviceTag(deviceTag)
                .spare(translateTaskSyncDTO.getSpare()).attach(translateTaskSyncDTO.getAttach()).build();
        if (EmptyUtils.isNotEmpty(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 对话翻译文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                translateTask.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = dialogueTranslateTaskService.save(translateTask);
        if (!result) {
            log.error("用户id：{}，同步对话翻译文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步对话翻译文件失败");
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步对话翻译文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.DIALOGUE_TRANSLATE).type(CloudFileSyncConstant.Type.FUNCTION)
                .name(name).fileUrl(translateTaskSyncDTO.getFileUrl()).format(translateTaskSyncDTO.getFormat())
                .fromLangId(translateTaskSyncDTO.getLangId()).toLangId(translateTaskSyncDTO.getToLangId())
                .fileType(translateTaskSyncDTO.getFileType()).createTime(translateTaskSyncDTO.getCreateTime())
                .fileSize(fileSize).userId(userId).appId(appId).identifier(translateTaskSyncDTO.getIdentifier())
                .appName(translateTaskSyncDTO.getAppName()).deviceTag(deviceTag).deviceType(translateTask.getDeviceType())
                .spare(translateTaskSyncDTO.getSpare()).attach(translateTaskSyncDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步对话翻译文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(translateTask.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 分页查询用户的对话翻译
     * @param translateTaskPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudDialogueTranslateTaskPageVO>> page(CloudDialogueTranslateTaskPageDTO translateTaskPageDTO) {
        LambdaQueryWrapper<CloudDialogueTranslateTask> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudDialogueTranslateTask::getUserId, translateTaskPageDTO.getUserId());
        sql.eq(CloudDialogueTranslateTask::getAppId, translateTaskPageDTO.getAppId());
        if (EmptyUtils.isNotEmpty(translateTaskPageDTO.getFileType())) {
            sql.eq(CloudDialogueTranslateTask::getFileType, translateTaskPageDTO.getFileType());
        }
        if (StringUtils.isNotBlank(translateTaskPageDTO.getKeyword())) {
            sql.like(CloudDialogueTranslateTask::getName, translateTaskPageDTO.getKeyword());
        }
        switch (translateTaskPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(translateTaskPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudDialogueTranslateTask::getAddTime);
                } else {
                    sql.orderByDesc(CloudDialogueTranslateTask::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(translateTaskPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudDialogueTranslateTask::getFileSize);
                } else {
                    sql.orderByDesc(CloudDialogueTranslateTask::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudDialogueTranslateTask::getAddTime);
        }
        IPage<CloudDialogueTranslateTaskPageVO> page = dialogueTranslateTaskService.page(new Page<>(translateTaskPageDTO.getPage(), translateTaskPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudDialogueTranslateTaskPageVO vo = new CloudDialogueTranslateTaskPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudDialogueTranslateTaskPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setTotal(page.getTotal());
        pageVo.setRecords(page.getRecords());
        return Response.ok(pageVo);
    }

    /**
     * 修改对话翻译记录名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        String newName = syncRecordRenameDTO.getNewName();
        Long id = syncRecordRenameDTO.getId();
        CloudDialogueTranslateTask translateTask = CloudDialogueTranslateTask.builder().id(id).name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = dialogueTranslateTaskService.updateById(translateTask);
        if (!result) {
            log.error("修改对话翻译id：{}, 文件名改为：{}，失败", id, newName);
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        return Response.ok(result);
    }

    /**
     * 删除对话翻译/批量删除
     * @param syncRecordDelDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO) {
        //删除同声传译记录
        Long appId = syncRecordDelDTO.getAppId();
        String userId = syncRecordDelDTO.getUserId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        List<Long> syncIdList = dialogueTranslateTaskService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = dialogueTranslateTaskService.remove(Wrappers.<CloudDialogueTranslateTask>lambdaQuery().eq(CloudDialogueTranslateTask::getUserId, userId)
                .eq(CloudDialogueTranslateTask::getAppId, appId).in(CloudDialogueTranslateTask::getId, delIdList));
        if (!rmBool) {
            log.error("删除对话翻译记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除对话翻译记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除对话翻译文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }

    /**
     * 校验同步的文件名称是否已存在
     *
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    @Override
    public boolean syncCheck(String userId, Long appId, String name) {
        //这里遵循索引最左匹配原则，使用 user_id 作为先决条件
        return dialogueTranslateTaskService.count(Wrappers.<CloudDialogueTranslateTask>lambdaQuery().eq(CloudDialogueTranslateTask::getUserId, userId)
                .eq(CloudDialogueTranslateTask::getAppId, appId).eq(CloudDialogueTranslateTask::getName, name)) > 0;
    }

    /**
     * 修改对话翻译表中的网盘同步记录id
     *
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = dialogueTranslateTaskService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改对话翻译表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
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
    public List<CloudDialogueTranslateTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return dialogueTranslateTaskService.getListByUIdAndIds(userId, appId, delIdList);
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
        return dialogueTranslateTaskService.count(Wrappers.<CloudDialogueTranslateTask>lambdaQuery().eq(CloudDialogueTranslateTask::getId, id)
                .eq(CloudDialogueTranslateTask::getUserId, userId).eq(CloudDialogueTranslateTask::getAppId, appId)) > 0;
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
    public boolean checkNewName(Long id, String userId, Long appId, String newName) {
        return dialogueTranslateTaskService.count(Wrappers.<CloudDialogueTranslateTask>lambdaQuery()
                .eq(CloudDialogueTranslateTask::getUserId, userId).eq(CloudDialogueTranslateTask::getAppId, appId)
                .eq(CloudDialogueTranslateTask::getName, newName).ne(CloudDialogueTranslateTask::getId, id)) > 0;
    }

}
