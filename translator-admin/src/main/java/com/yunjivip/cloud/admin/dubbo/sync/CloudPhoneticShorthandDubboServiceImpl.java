package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudPhoneticShorthand;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.admin.service.CloudPhoneticShorthandService;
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
import com.yunjivip.cloud.dubbo.service.CloudPhoneticShorthandDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudPhoneticShorthandDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudPhoneticShorthandPageVO;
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
 * 语音速记网盘服务实现
 */
@Slf4j
@DubboService
public class CloudPhoneticShorthandDubboServiceImpl implements CloudPhoneticShorthandDubboService {

    @Autowired
    private CloudPhoneticShorthandService phoneticShorthandService;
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
        //这里遵循索引最左匹配原则，使用 user_id 作为先决条件
        return phoneticShorthandService.count(Wrappers.<CloudPhoneticShorthand>lambdaQuery().eq(CloudPhoneticShorthand::getUserId, userId)
                .eq(CloudPhoneticShorthand::getAppId, appId).eq(CloudPhoneticShorthand::getName, name)) > 0;
    }

    /**
     * 同步语音速记
     * @param phoneticShorthandSyncDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudPhoneticShorthandSyncDTO phoneticShorthandSyncDTO) {
        Long appId = phoneticShorthandSyncDTO.getAppId();
        String name = phoneticShorthandSyncDTO.getName();
        String userId = phoneticShorthandSyncDTO.getUserId();
        Long fileSize = phoneticShorthandSyncDTO.getFileSize();
        String deviceTag = phoneticShorthandSyncDTO.getDeviceTag();
        Long toFileSize = phoneticShorthandSyncDTO.getToFileSize();
        CloudPhoneticShorthand phoneticShorthand = CloudPhoneticShorthand.builder()
                .id(phoneticShorthandSyncDTO.getId() == null ? SnowFlake.nextId() : phoneticShorthandSyncDTO.getId())
                .langId(phoneticShorthandSyncDTO.getLangId()).name(name).fileUrl(phoneticShorthandSyncDTO.getFileUrl())
                .voiceFileUrl(phoneticShorthandSyncDTO.getVoiceFileUrl()).format(phoneticShorthandSyncDTO.getFormat())
                .fileType(phoneticShorthandSyncDTO.getFileType()).fileDesc(phoneticShorthandSyncDTO.getFileDesc())
                .fileSize(fileSize).time(phoneticShorthandSyncDTO.getTime()).addTime(LocalDateTime.now())
                .createTime(phoneticShorthandSyncDTO.getCreateTime()).localTime(phoneticShorthandSyncDTO.getLocalTime())
                .identifier(phoneticShorthandSyncDTO.getIdentifier()).appName(phoneticShorthandSyncDTO.getAppName())
                .userId(userId).appId(appId).deviceTag(deviceTag).spare(phoneticShorthandSyncDTO.getSpare())
                .attach(phoneticShorthandSyncDTO.getAttach()).toFileSize(toFileSize).build();
        if (EmptyUtils.isNotEmpty(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 语音速记文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                phoneticShorthand.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = phoneticShorthandService.save(phoneticShorthand);
        if (!result) {
            log.error("用户id：{}，同步语音速记文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步语音速记文件失败");
        }
        if(EmptyUtils.isNotEmpty(toFileSize)){
            fileSize = fileSize + toFileSize;
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步语音速记文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.VOICE_SHORTHAND).type(CloudFileSyncConstant.Type.FUNCTION)
                .name(name).fileUrl(phoneticShorthandSyncDTO.getFileUrl()).format(phoneticShorthandSyncDTO.getFormat())
                .fromLangId(phoneticShorthandSyncDTO.getLangId()).fileSize(phoneticShorthandSyncDTO.getFileSize())
                .time(phoneticShorthandSyncDTO.getTime()).toFileUrl(phoneticShorthandSyncDTO.getVoiceFileUrl())
                .fileType(phoneticShorthandSyncDTO.getFileType()).createTime(phoneticShorthandSyncDTO.getCreateTime())
                .userId(userId).appId(appId).identifier(phoneticShorthandSyncDTO.getIdentifier()).deviceTag(deviceTag)
                .appName(phoneticShorthandSyncDTO.getAppName()).deviceType(phoneticShorthand.getDeviceType())
                .spare(phoneticShorthandSyncDTO.getSpare()).attach(phoneticShorthandSyncDTO.getAttach())
                .toFileSize(toFileSize).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步语音速记文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(phoneticShorthand.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 修改语音速记表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = phoneticShorthandService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改语音速记表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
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
        return phoneticShorthandService.count(Wrappers.<CloudPhoneticShorthand>lambdaQuery().eq(CloudPhoneticShorthand::getId, id)
                .eq(CloudPhoneticShorthand::getUserId, userId).eq(CloudPhoneticShorthand::getAppId, appId)) > 0;
    }

    /**
     * 修改语音速记记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        String newName = syncRecordRenameDTO.getNewName();
        Long id = syncRecordRenameDTO.getId();
        CloudPhoneticShorthand phoneticShorthand = CloudPhoneticShorthand.builder().id(id).name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = phoneticShorthandService.updateById(phoneticShorthand);
        if (!result) {
            log.error("修改语音速记id：{}, 文件名改为：{}，失败", id, newName);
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
    public List<CloudPhoneticShorthandDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return phoneticShorthandService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 删除语音速记/批量删除
     * @param syncRecordDelDTO
     * @return
     */
    @Override
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO) {
        Long appId = syncRecordDelDTO.getAppId();
        String userId = syncRecordDelDTO.getUserId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        List<Long> syncIdList = phoneticShorthandService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = phoneticShorthandService.remove(Wrappers.<CloudPhoneticShorthand>lambdaQuery().eq(CloudPhoneticShorthand::getUserId, userId)
                .eq(CloudPhoneticShorthand::getAppId, appId).in(CloudPhoneticShorthand::getId, delIdList));
        if (!rmBool) {
            log.error("删除语音速记记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除语音速记记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除语音速记文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }

    /**
     * 分页查询用户语音速记列表
     * @param phoneticShorthandPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudPhoneticShorthandPageVO>> getPageList(CloudPhoneticShorthandPageDTO phoneticShorthandPageDTO) {
        LambdaQueryWrapper<CloudPhoneticShorthand> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudPhoneticShorthand::getAppId, phoneticShorthandPageDTO.getAppId());
        sql.eq(CloudPhoneticShorthand::getUserId, phoneticShorthandPageDTO.getUserId());
        if (StringUtils.isNotBlank(phoneticShorthandPageDTO.getKeyword())) {
            sql.like(CloudPhoneticShorthand::getName, phoneticShorthandPageDTO.getKeyword());
        }
        switch (phoneticShorthandPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(phoneticShorthandPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudPhoneticShorthand::getAddTime);
                } else {
                    sql.orderByDesc(CloudPhoneticShorthand::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(phoneticShorthandPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudPhoneticShorthand::getFileSize);
                } else {
                    sql.orderByDesc(CloudPhoneticShorthand::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudPhoneticShorthand::getAddTime);
        }
        IPage<CloudPhoneticShorthandPageVO> page = phoneticShorthandService.page(new Page<>(phoneticShorthandPageDTO.getPage(), phoneticShorthandPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudPhoneticShorthandPageVO vo = new CloudPhoneticShorthandPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudPhoneticShorthandPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setRecords(page.getRecords());
        pageVo.setTotal(page.getTotal());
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
        return phoneticShorthandService.count(Wrappers.<CloudPhoneticShorthand>lambdaQuery()
                .eq(CloudPhoneticShorthand::getUserId, userId).eq(CloudPhoneticShorthand::getAppId, appId)
                .eq(CloudPhoneticShorthand::getName, newName).ne(CloudPhoneticShorthand::getId, id)) > 0;
    }

}

