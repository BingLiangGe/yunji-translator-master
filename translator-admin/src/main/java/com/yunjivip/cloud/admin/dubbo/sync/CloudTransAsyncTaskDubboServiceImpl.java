package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudFileSync;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncSubTask;
import com.yunjivip.cloud.admin.model.sync.CloudTransAsyncTask;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.model.vsp.VspAppInfo;
import com.yunjivip.cloud.admin.service.*;
import com.yunjivip.cloud.admin.service.trans.TransDeviceService;
import com.yunjivip.cloud.core.enums.ResponseStatus;
import com.yunjivip.cloud.core.exceptions.BusinessException;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.core.utils.SnowFlake;
import com.yunjivip.cloud.dubbo.constants.CloudFileSyncConstant;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.service.CloudTransAsyncTaskDubboService;
import com.yunjivip.cloud.dubbo.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 录音转写同步网盘服务实现
 * @author cyr
 * @date 2021/8/10
 */
@Slf4j
@DubboService
public class CloudTransAsyncTaskDubboServiceImpl implements CloudTransAsyncTaskDubboService {
    @Autowired
    private CloudTransAsyncTaskService transAsyncTaskService;
    @Autowired
    private CloudTransAsyncSubTaskService transAsyncSubTaskService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 分页查询用户录音转写同步记录列表
     * @param asyncTaskPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudTransAsyncTaskPageVO>> page(CloudTransAsyncTaskPageDTO asyncTaskPageDTO) {
        LambdaQueryWrapper<CloudTransAsyncTask> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudTransAsyncTask::getAppId, asyncTaskPageDTO.getAppId());
        sql.eq(CloudTransAsyncTask::getUserId, asyncTaskPageDTO.getUserId());
        if (StringUtils.isNotBlank(asyncTaskPageDTO.getKeyword())) {
            sql.like(CloudTransAsyncTask::getName, asyncTaskPageDTO.getKeyword());
        }
        switch (asyncTaskPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(asyncTaskPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTransAsyncTask::getAddTime);
                } else {
                    sql.orderByDesc(CloudTransAsyncTask::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(asyncTaskPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTransAsyncTask::getFileSize);
                } else {
                    sql.orderByDesc(CloudTransAsyncTask::getFileSize);
                }
                break;
            default:
                sql.orderByDesc(CloudTransAsyncTask::getAddTime);
        }
        IPage<CloudTransAsyncTaskPageVO> page = transAsyncTaskService.page(new Page<>(asyncTaskPageDTO.getPage(), asyncTaskPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudTransAsyncTaskPageVO vo = new CloudTransAsyncTaskPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudTransAsyncTaskPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setRecords(page.getRecords());
        pageVo.setTotal(page.getTotal());
        return Response.ok(pageVo);
    }

    /**
     * 分页查询用户录音转写子任务列表
     * @param asyncSubPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudTransAsyncSubTaskPageVO>> getSubTaskPageList(TransAsyncSubPageDTO asyncSubPageDTO) {
        LambdaQueryWrapper<CloudTransAsyncSubTask> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudTransAsyncSubTask::getTaskId, asyncSubPageDTO.getId());
        if (StringUtils.isNotBlank(asyncSubPageDTO.getKeyword())) {
            sql.like(CloudTransAsyncSubTask::getName, asyncSubPageDTO.getKeyword());
        }
        switch (asyncSubPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(asyncSubPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTransAsyncSubTask::getAddTime);
                } else {
                    sql.orderByDesc(CloudTransAsyncSubTask::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(asyncSubPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudTransAsyncSubTask::getFileSize);
                } else {
                    sql.orderByDesc(CloudTransAsyncSubTask::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudTransAsyncSubTask::getAddTime);
        }
        IPage<CloudTransAsyncSubTaskPageVO> page = transAsyncSubTaskService.page(new Page<>(asyncSubPageDTO.getPage(), asyncSubPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudTransAsyncSubTaskPageVO vo = new CloudTransAsyncSubTaskPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudTransAsyncSubTaskPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setRecords(page.getRecords());
        pageVo.setTotal(page.getTotal());
        return Response.ok(pageVo);
    }

    /**
     * 校验同步的文件名称是否已存在
     * @param userId
     * @param appId
     * @param name
     * @return
     */
    @Override
    public boolean syncCheck(String userId, Long appId, String name) {
        return transAsyncTaskService.count(Wrappers.<CloudTransAsyncTask>lambdaQuery().eq(CloudTransAsyncTask::getUserId, userId)
                .eq(CloudTransAsyncTask::getAppId, appId).eq(CloudTransAsyncTask::getName, name)) > 0;
    }

    /**
     * 同步用户录音转写文件
     * @param transAsyncTaskSyncDTO
     * @return
     */
    @Override
    public AsyncTaskSyncReturnVO sync(CloudTransAsyncTaskSyncDTO transAsyncTaskSyncDTO) {
        Long appId = transAsyncTaskSyncDTO.getAppId();
        String name = transAsyncTaskSyncDTO.getName();
        String userId = transAsyncTaskSyncDTO.getUserId();
        Long fileSize = transAsyncTaskSyncDTO.getFileSize();
        String deviceTag = transAsyncTaskSyncDTO.getDeviceTag();
        Long taskId = SnowFlake.nextId();
        CloudTransAsyncTask transAsyncTask = CloudTransAsyncTask.builder().id(taskId).name(name)
                .fileUrl(transAsyncTaskSyncDTO.getFileUrl()).voiceUrl(transAsyncTaskSyncDTO.getVoiceUrl())
                .xmlUrl(transAsyncTaskSyncDTO.getXmlUrl()).time(transAsyncTaskSyncDTO.getTime())
                .fileSize(fileSize).langId(transAsyncTaskSyncDTO.getLangId()).userId(userId)
                .recordTransId(transAsyncTaskSyncDTO.getRecordTransId()).addTime(LocalDateTime.now())
                .createTime(transAsyncTaskSyncDTO.getCreateTime()).localTime(transAsyncTaskSyncDTO.getLocalTime())
                .identifier(transAsyncTaskSyncDTO.getIdentifier()).appName(transAsyncTaskSyncDTO.getAppName())
                .appId(appId).status(transAsyncTaskSyncDTO.getStatus()).deviceTag(deviceTag)
                .spare(transAsyncTaskSyncDTO.getSpare()).attach(transAsyncTaskSyncDTO.getAttach()).build();
        if (EmptyUtils.isNotEmpty(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)){
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 录音转写文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                transAsyncTask.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = transAsyncTaskService.save(transAsyncTask);
        if (!result) {
            log.error("用户id：{}，同步录音转写文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步用户录音转写文件失败");
        }
        List<CloudTransAsyncSubTaskDTO> subTaskList = transAsyncTaskSyncDTO.getSubTask();
        if(EmptyUtils.isNotEmpty(subTaskList)){
            Long subTaskFileSize = subTaskList.stream().map(CloudTransAsyncSubTaskDTO::getFileSize).reduce(0L, Long::sum);
            fileSize = fileSize + subTaskFileSize;
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步录音转写文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.TRANS_ASYNC_TASK).type(CloudFileSyncConstant.Type.FUNCTION)
                .name(name).fileUrl(transAsyncTaskSyncDTO.getFileUrl()).fromLangId(transAsyncTaskSyncDTO.getLangId())
                .fileSize(transAsyncTaskSyncDTO.getFileSize()).fileType(CloudFileSyncConstant.FileType.VOICE_BAND)
                .time(transAsyncTaskSyncDTO.getTime()).xmlUrl(transAsyncTaskSyncDTO.getXmlUrl())
                .createTime(transAsyncTaskSyncDTO.getCreateTime()).identifier(transAsyncTaskSyncDTO.getIdentifier())
                .userId(userId).appId(appId).deviceTag(deviceTag).appName(transAsyncTaskSyncDTO.getAppName())
                .deviceType(transAsyncTask.getDeviceType()).voiceUrl(transAsyncTaskSyncDTO.getVoiceUrl())
                .recordTransId(transAsyncTaskSyncDTO.getRecordTransId()).spare(transAsyncTaskSyncDTO.getSpare())
                .attach(transAsyncTaskSyncDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步录音转写文件后保存用户id：{}，appId：{}, 的网盘文件同步记录失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        List<AsyncSubTaskSyncVO> subTaskSyncVOS = new ArrayList<>();
        //存在子任务时保存子任务
        result = batchSubTask(transAsyncTaskSyncDTO, appId, userId, deviceTag, taskId, transAsyncTask, result, subTaskList, subTaskSyncVOS);
        AsyncTaskSyncReturnVO taskSyncReturnVO = AsyncTaskSyncReturnVO.builder().result(result)
                .id(taskId).syncId(fileSyncAddDTO.getId()).subTaskSyncVOS(subTaskSyncVOS).build();
        return taskSyncReturnVO;
    }

    /**
     * 修改同步录音转写和子任务表中的网盘同步记录id
     * @param taskSyncReturnVO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncIds(AsyncTaskSyncReturnVO taskSyncReturnVO) {
        boolean result = transAsyncTaskService.updateSyncId(taskSyncReturnVO.getSyncId(), taskSyncReturnVO.getId());
        if (!result) {
            log.error("修改录音转写表中记录id：{}, 的网盘同步记录id：{}, 失败", taskSyncReturnVO.getId(), taskSyncReturnVO.getSyncId());
            throw new RuntimeException("修改录音转写记录的网盘同步记录id失败");
        }
        List<AsyncSubTaskSyncVO> subTaskSyncVOS = taskSyncReturnVO.getSubTaskSyncVOS();
        if(EmptyUtils.isNotEmpty(subTaskSyncVOS)) {
            List<CloudTransAsyncSubTask> asyncSubTaskList = new ArrayList<>();
            for (AsyncSubTaskSyncVO subTaskSyncVO : subTaskSyncVOS) {
                CloudTransAsyncSubTask transAsyncSubTask = CloudTransAsyncSubTask.builder().id(subTaskSyncVO.getId())
                        .syncId(subTaskSyncVO.getSyncId()).updateTime(LocalDateTime.now()).build();
                asyncSubTaskList.add(transAsyncSubTask);
            }
            if(asyncSubTaskList.size() >0){
                result = transAsyncSubTaskService.updateBatchById(asyncSubTaskList);
                if (!result) {
                    log.error("修改录音转写子任务表中记录上级任务id：{}, 的网盘同步记录失败", taskSyncReturnVO.getId());
                    throw new RuntimeException("修改录音转写子任务的网盘同步记录id失败");
                }
            }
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
        return transAsyncTaskService.count(Wrappers.<CloudTransAsyncTask>lambdaQuery().eq(CloudTransAsyncTask::getId, id)
                .eq(CloudTransAsyncTask::getUserId, userId).eq(CloudTransAsyncTask::getAppId, appId)) > 0;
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
        return transAsyncTaskService.count(Wrappers.<CloudTransAsyncTask>lambdaQuery()
                .eq(CloudTransAsyncTask::getUserId, userId).eq(CloudTransAsyncTask::getAppId, appId)
                .eq(CloudTransAsyncTask::getName, newName).ne(CloudTransAsyncTask::getId, id)) > 0;
    }

    /**
     * 修改用户录音转写记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        Long id = syncRecordRenameDTO.getId();
        String newName = syncRecordRenameDTO.getNewName();
        CloudTransAsyncTask photoTrans = CloudTransAsyncTask.builder().id(id).name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = transAsyncTaskService.updateById(photoTrans);
        if (!result) {
            log.error("修改录音转写记录id：{}, 文件名改为：{}，失败", id, newName);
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
    public List<CloudTransAsyncTaskDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return transAsyncTaskService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 根据记录id集合查询录音转写子任务集合
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudTransAsyncTaskDelVO> getSubTasksByIds(List<Long> delIdList) {
        return transAsyncSubTaskService.getSubTasksByTaskIds(delIdList);
    }

    /**
     * 删除/批量删除用户录音转写记录
     * @param syncRecordDelDTO
     * @param syncIdList
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO, List<Long> syncIdList, List<CloudTransAsyncTaskDelVO> subTaskDelVOList) {
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        Long appId = syncRecordDelDTO.getAppId();
        String userId = syncRecordDelDTO.getUserId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        boolean rmBool = transAsyncTaskService.remove(Wrappers.<CloudTransAsyncTask>lambdaQuery().eq(CloudTransAsyncTask::getUserId, userId)
                .eq(CloudTransAsyncTask::getAppId, appId).in(CloudTransAsyncTask::getId, delIdList));
        if (!rmBool) {
            log.error("删除录音转写记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        if(EmptyUtils.isNotEmpty(subTaskDelVOList)){
            rmBool = transAsyncSubTaskService.remove(Wrappers.<CloudTransAsyncSubTask>lambdaQuery().in(CloudTransAsyncSubTask::getTaskId, delIdList));
            if (!rmBool) {
                log.error("批量删除录音转写子任务的上级任务记录id为：{}, 失败", JSON.toJSONString(delIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除录音转写记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除录音转写文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }

    /**
     * 批量保存录音转写子任务
     * @param transAsyncTaskSyncDTO
     * @param appId
     * @param userId
     * @param deviceTag
     * @param taskId
     * @param transAsyncTask
     * @param result
     * @param subTaskList
     * @param subTaskSyncVOS
     * @return
     */
    private Boolean batchSubTask(CloudTransAsyncTaskSyncDTO transAsyncTaskSyncDTO, Long appId, String userId, String deviceTag, Long taskId, CloudTransAsyncTask transAsyncTask, Boolean result, List<CloudTransAsyncSubTaskDTO> subTaskList, List<AsyncSubTaskSyncVO> subTaskSyncVOS) {
        if(EmptyUtils.isNotEmpty(subTaskList)) {
            List<CloudTransAsyncSubTask> asyncSubTaskList = new ArrayList<>();
            List<CloudFileSync> fileSyncList = new ArrayList<>();
            for (CloudTransAsyncSubTaskDTO transAsyncSubTaskDTO : subTaskList) {
                Long subTaskId = SnowFlake.nextId();
                CloudTransAsyncSubTask transAsyncSubTask = CloudTransAsyncSubTask.builder().id(subTaskId).taskId(taskId)
                        .fileUrl(transAsyncSubTaskDTO.getFileUrl()).fileSize(transAsyncSubTaskDTO.getFileSize())
                        .name(transAsyncSubTaskDTO.getName()).isTransferTxt(transAsyncSubTaskDTO.getIsTransferTxt())
                        .langId(transAsyncSubTaskDTO.getLangId()).fromId(transAsyncSubTaskDTO.getFromId())
                        .toId(transAsyncSubTaskDTO.getToId()).identifier(transAsyncSubTaskDTO.getIdentifier())
                        .status(transAsyncSubTaskDTO.getStatus()).createTime(transAsyncSubTaskDTO.getCreateTime())
                        .addTime(LocalDateTime.now()).localTime(transAsyncSubTaskDTO.getLocalTime()).build();
                asyncSubTaskList.add(transAsyncSubTask);
                Long syncId = SnowFlake.nextId();
                CloudFileSync cloudFileSync = CloudFileSync.builder().id(syncId).name(transAsyncSubTaskDTO.getName())
                        .model(CloudFileSyncConstant.Model.TRANS_ASYNC_TASK).type(CloudFileSyncConstant.Type.FUNCTION)
                        .fileUrl(transAsyncSubTaskDTO.getFileUrl()).fileType(CloudFileSyncConstant.FileType.DOCUMENT)
                        .fileSize(transAsyncSubTaskDTO.getFileSize()).fromLangId(transAsyncSubTaskDTO.getFromId())
                        .toLangId(transAsyncSubTaskDTO.getToId()).identifier(transAsyncSubTaskDTO.getIdentifier())
                        .createTime(transAsyncSubTaskDTO.getCreateTime()).appName(transAsyncTaskSyncDTO.getAppName())
                        .userId(userId).appId(appId).deviceTag(deviceTag).deviceType(transAsyncTask.getDeviceType()).parentTaskId(taskId)
                        .status(transAsyncSubTaskDTO.getStatus()).langId(transAsyncSubTaskDTO.getLangId()).build();
                fileSyncList.add(cloudFileSync);
                AsyncSubTaskSyncVO subTaskSyncVO = AsyncSubTaskSyncVO.builder().id(subTaskId).syncId(syncId).build();
                subTaskSyncVOS.add(subTaskSyncVO);
            }
            result = transAsyncSubTaskService.saveBatch(asyncSubTaskList);
            if (!result) {
                log.error("同步录音转写记录taskId：{}，批量保存子任务数据失败", taskId);
                throw new RuntimeException("同步用户录音转写文件失败");
            }
            result = fileSyncService.saveBatch(fileSyncList);
            if (!result) {
                log.error("同步录音转写记录taskId：{}, 批量保存子任务的网盘文件同步记录失败", taskId);
                throw new RuntimeException("保存转写子任务网盘文件同步记录失败");
            }
        }
        return result;
    }
}