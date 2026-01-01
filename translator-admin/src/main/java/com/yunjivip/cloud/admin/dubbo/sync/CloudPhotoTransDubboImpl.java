package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudPhotoTrans;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.admin.service.CloudPhotoTransService;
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
import com.yunjivip.cloud.dubbo.service.CloudPhotoTransDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudPhotoTransPageVO;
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
 * 拍照翻译网盘服务实现
 * @author cyr
 * @date 2021/8/9
 */
@Slf4j
@DubboService
public class CloudPhotoTransDubboImpl implements CloudPhotoTransDubboService {
    @Autowired
    private CloudPhotoTransService photoTransService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 分页查询拍照翻译记录列表
     * @param photoTransPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudPhotoTransPageVO>> page(CloudPhotoTransPageDTO photoTransPageDTO) {
        LambdaQueryWrapper<CloudPhotoTrans> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudPhotoTrans::getAppId, photoTransPageDTO.getAppId());
        sql.eq(CloudPhotoTrans::getUserId, photoTransPageDTO.getUserId());
        if (StringUtils.isNotBlank(photoTransPageDTO.getKeyword())) {
            sql.like(CloudPhotoTrans::getName, photoTransPageDTO.getKeyword());
        }
        switch (photoTransPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(photoTransPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudPhotoTrans::getAddTime);
                } else {
                    sql.orderByDesc(CloudPhotoTrans::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(photoTransPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudPhotoTrans::getFileSize);
                } else {
                    sql.orderByDesc(CloudPhotoTrans::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudPhotoTrans::getAddTime);
        }
        IPage<CloudPhotoTransPageVO> page = photoTransService.page(new Page<>(photoTransPageDTO.getPage(), photoTransPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudPhotoTransPageVO vo = new CloudPhotoTransPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudPhotoTransPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setTotal(page.getTotal());
        pageVo.setRecords(page.getRecords());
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
        return photoTransService.count(Wrappers.<CloudPhotoTrans>lambdaQuery().eq(CloudPhotoTrans::getUserId, userId)
                .eq(CloudPhotoTrans::getAppId, appId).eq(CloudPhotoTrans::getName, name)) > 0;
    }

    /**
     * 同步拍照翻译
     * @param photoTransSyncDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudPhotoTransSyncDTO photoTransSyncDTO) {
        String name = photoTransSyncDTO.getName();
        String userId = photoTransSyncDTO.getUserId();
        Long fileSize = photoTransSyncDTO.getFileSize();
        Long appId = photoTransSyncDTO.getAppId();
        //如果拍照翻译后续有新的子对话同步过来，前端需要传入已经同步过的对话ID，否则视为新的对话
        String deviceTag = photoTransSyncDTO.getDeviceTag();
        CloudPhotoTrans cloudPhotoTrans = CloudPhotoTrans.builder().id(SnowFlake.nextId()).name(name)
                .langId(photoTransSyncDTO.getLangId()).toLangId(photoTransSyncDTO.getToLangId()).fileSize(fileSize)
                .fileUrl(photoTransSyncDTO.getFileUrl()).xmlUrl(photoTransSyncDTO.getXmlUrl())
                .xmlSize(photoTransSyncDTO.getXmlSize()).format(photoTransSyncDTO.getFormat()).addTime(LocalDateTime.now())
                .createTime(photoTransSyncDTO.getCreateTime()).localTime(photoTransSyncDTO.getLocalTime())
                .identifier(photoTransSyncDTO.getIdentifier()).appName(photoTransSyncDTO.getAppName())
                .userId(userId).appId(appId).deviceTag(deviceTag).spare(photoTransSyncDTO.getSpare())
                .attach(photoTransSyncDTO.getAttach()).build();
        if (StringUtils.isNotBlank(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 拍照翻译文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                cloudPhotoTrans.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = photoTransService.save(cloudPhotoTrans);
        if (!result) {
            log.error("用户id：{}，同步拍照翻译文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步拍照翻译文件失败");
        }
        if(EmptyUtils.isNotEmpty(photoTransSyncDTO.getXmlSize())){
            fileSize = fileSize + photoTransSyncDTO.getXmlSize();
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步拍照翻译文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.PHOTO_TRANS).type(CloudFileSyncConstant.Type.EXPORT_SYNC)
                .name(name).fileUrl(photoTransSyncDTO.getFileUrl()).format(photoTransSyncDTO.getFormat())
                .fromLangId(photoTransSyncDTO.getLangId()).toLangId(photoTransSyncDTO.getToLangId())
                .fileType(CloudFileSyncConstant.FileType.DOCUMENT).createTime(photoTransSyncDTO.getCreateTime())
                .fileSize(photoTransSyncDTO.getFileSize()).xmlUrl(photoTransSyncDTO.getXmlUrl())
                .xmlSize(photoTransSyncDTO.getXmlSize()).identifier(photoTransSyncDTO.getIdentifier())
                .userId(userId).appId(appId).deviceTag(deviceTag).appName(photoTransSyncDTO.getAppName())
                .deviceType(cloudPhotoTrans.getDeviceType()).spare(photoTransSyncDTO.getSpare())
                .attach(photoTransSyncDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步拍照翻译文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(cloudPhotoTrans.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 修改拍照翻译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = photoTransService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改拍照翻译表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
        }
        return Response.ok(result);
    }

    /**
     * 修改拍照翻译文件名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        Long id = syncRecordRenameDTO.getId();
        String newName = syncRecordRenameDTO.getNewName();
        CloudPhotoTrans photoTrans = CloudPhotoTrans.builder().id(id).name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = photoTransService.updateById(photoTrans);
        if (!result) {
            log.error("修改拍照翻译id：{}, 文件名改为：{}，失败", id, newName);
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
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
        return photoTransService.count(Wrappers.<CloudPhotoTrans>lambdaQuery().eq(CloudPhotoTrans::getId, id)
                .eq(CloudPhotoTrans::getUserId, userId).eq(CloudPhotoTrans::getAppId, appId)) > 0;
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudPhotoTransDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return photoTransService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 删除拍照翻译/批量删除
     * @param syncRecordDelDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO) {
        //删除拍照翻译记录
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        Long appId = syncRecordDelDTO.getAppId();
        String userId = syncRecordDelDTO.getUserId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        List<Long> syncIdList = photoTransService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = photoTransService.remove(Wrappers.<CloudPhotoTrans>lambdaQuery().eq(CloudPhotoTrans::getUserId, userId)
                .eq(CloudPhotoTrans::getAppId, appId).in(CloudPhotoTrans::getId, delIdList));
        if (!rmBool) {
            log.error("删除拍照翻译记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除拍照翻译记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除拍照翻译文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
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
        return photoTransService.count(Wrappers.<CloudPhotoTrans>lambdaQuery()
                .eq(CloudPhotoTrans::getUserId, userId).eq(CloudPhotoTrans::getAppId, appId)
                .eq(CloudPhotoTrans::getName, newName).ne(CloudPhotoTrans::getId, id)) > 0;
    }
}