package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudSimultaneousInterpretation;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.admin.service.CloudSimultaneousInterpretationService;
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
import com.yunjivip.cloud.dubbo.service.CloudSimultaneousInterpretationDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudSimultaneousInterpretationPageVO;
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
 * @Description: 同声传译网盘服务实现
 * @Author: PX
 * @Date: 2021/9/18 14:09
 */
@Slf4j
@DubboService
public class CloudSimultaneousInterpretationDubboServiceImpl implements CloudSimultaneousInterpretationDubboService {
    @Autowired
    private CloudSimultaneousInterpretationService simultaneousInterpretationService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 同步同声传译数据
     * TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
     * @param simultaneousInterpretationDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudSimultaneousInterpretationSyncDTO simultaneousInterpretationDTO) {
        String userId = simultaneousInterpretationDTO.getUserId();
        String name = simultaneousInterpretationDTO.getName();
        Long fileSize = simultaneousInterpretationDTO.getFileSize();
        Long appId = simultaneousInterpretationDTO.getAppId();
        //如果同声传译后续有新的子对话同步过来，前端需要传入已经同步过的对话ID，否则视为新的对话
        String deviceTag = simultaneousInterpretationDTO.getDeviceTag();
        CloudSimultaneousInterpretation simultaneousInterpretation = CloudSimultaneousInterpretation.builder()
                .id(simultaneousInterpretationDTO.getId() == null ? SnowFlake.nextId() : simultaneousInterpretationDTO.getId())
                .name(name).langId(simultaneousInterpretationDTO.getLangId()).toLangId(simultaneousInterpretationDTO.getToLangId())
                .fileUrl(simultaneousInterpretationDTO.getFileUrl()).format(simultaneousInterpretationDTO.getFormat())
                .fileSize(fileSize).fileDesc(simultaneousInterpretationDTO.getFileDesc()).fileType(simultaneousInterpretationDTO.getFileType())
                .addTime(LocalDateTime.now()).createTime(simultaneousInterpretationDTO.getCreateTime()).userId(userId)
                .localTime(simultaneousInterpretationDTO.getLocalTime()).identifier(simultaneousInterpretationDTO.getIdentifier())
                .appId(appId).appName(simultaneousInterpretationDTO.getAppName()).deviceTag(deviceTag)
                .spare(simultaneousInterpretationDTO.getSpare()).attach(simultaneousInterpretationDTO.getAttach()).build();
        if (StringUtils.isNotBlank(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 同声传译文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                simultaneousInterpretation.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = simultaneousInterpretationService.save(simultaneousInterpretation);
        if (!result) {
            log.error("用户id：{}，同步同声传译文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步同声传译文件失败");
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步同声传译文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(CloudFileSyncConstant.Model.SIMULTANEOUS_INTERPRETING).type(CloudFileSyncConstant.Type.FUNCTION)
                .name(name).fileUrl(simultaneousInterpretationDTO.getFileUrl()).format(simultaneousInterpretationDTO.getFormat())
                .fromLangId(simultaneousInterpretationDTO.getLangId()).toLangId(simultaneousInterpretationDTO.getToLangId())
                .fileType(simultaneousInterpretationDTO.getFileType()).createTime(simultaneousInterpretationDTO.getCreateTime())
                .fileSize(fileSize).userId(userId).appId(appId).identifier(simultaneousInterpretationDTO.getIdentifier()).deviceTag(deviceTag)
                .appName(simultaneousInterpretationDTO.getAppName()).deviceType(simultaneousInterpretation.getDeviceType())
                .spare(simultaneousInterpretationDTO.getSpare()).attach(simultaneousInterpretationDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步同声传译文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(simultaneousInterpretation.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 修改同声传译记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        Long id = syncRecordRenameDTO.getId();
        String newName = syncRecordRenameDTO.getNewName();
        CloudSimultaneousInterpretation simultaneousInterpretation = CloudSimultaneousInterpretation.builder().id(id)
                .name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = simultaneousInterpretationService.updateById(simultaneousInterpretation);
        if (!result) {
            log.error("修改同声传译id：{}, 文件名改为：{}，失败", id, newName);
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        return Response.ok(result);
    }

    /**
     * 分页查询用户同声传译列表
     *
     * @param simultaneousInterpretationPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudSimultaneousInterpretationPageVO>> page(CloudSimultaneousInterpretationPageDTO simultaneousInterpretationPageDTO) {
        LambdaQueryWrapper<CloudSimultaneousInterpretation> sql = new LambdaQueryWrapper<>();
        sql.eq(CloudSimultaneousInterpretation::getAppId, simultaneousInterpretationPageDTO.getAppId());
        sql.eq(CloudSimultaneousInterpretation::getUserId, simultaneousInterpretationPageDTO.getUserId());
        if (EmptyUtils.isNotEmpty(simultaneousInterpretationPageDTO.getFileType())) {
            sql.eq(CloudSimultaneousInterpretation::getFileType, simultaneousInterpretationPageDTO.getFileType());
        }
        if (EmptyUtils.isNotEmpty(simultaneousInterpretationPageDTO.getKeyword())) {
            sql.like(CloudSimultaneousInterpretation::getName, simultaneousInterpretationPageDTO.getKeyword());
        }
        switch (simultaneousInterpretationPageDTO.getSortType()) {
            case 1:
                if ("asc".equalsIgnoreCase(simultaneousInterpretationPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudSimultaneousInterpretation::getAddTime);
                } else {
                    sql.orderByDesc(CloudSimultaneousInterpretation::getAddTime);
                }
                break;
            case 2:
                if ("asc".equalsIgnoreCase(simultaneousInterpretationPageDTO.getSortRule())) {
                    sql.orderByAsc(CloudSimultaneousInterpretation::getFileSize);
                } else {
                    sql.orderByDesc(CloudSimultaneousInterpretation::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudSimultaneousInterpretation::getAddTime);
        }
        IPage<CloudSimultaneousInterpretationPageVO> page = simultaneousInterpretationService.page(new Page<>(simultaneousInterpretationPageDTO.getPage(), simultaneousInterpretationPageDTO.getPageSize()), sql)
                .convert(record -> {
                    CloudSimultaneousInterpretationPageVO vo = new CloudSimultaneousInterpretationPageVO();
                    BeanUtils.copyProperties(record, vo);
                    return vo;
                });
        PageVo<CloudSimultaneousInterpretationPageVO> pageVo = new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getSize());
        pageVo.setRecords(page.getRecords());
        pageVo.setTotal(page.getTotal());
        return Response.ok(pageVo);
    }

    /**
     * 删除/批量删除同声传译记录
     *
     * @param syncRecordDelDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(CloudSyncRecordDelDTO syncRecordDelDTO) {
        //删除同声传译记录
        List<Long> delIdList = syncRecordDelDTO.getDelIdList();
        String userId = syncRecordDelDTO.getUserId();
        Long appId = syncRecordDelDTO.getAppId();
        Long fileSize = syncRecordDelDTO.getDelFileSize();
        List<Long> syncIdList = simultaneousInterpretationService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = simultaneousInterpretationService.remove(Wrappers.<CloudSimultaneousInterpretation>lambdaQuery().eq(CloudSimultaneousInterpretation::getUserId, userId)
                .eq(CloudSimultaneousInterpretation::getAppId, appId).in(CloudSimultaneousInterpretation::getId, delIdList));
        if (!rmBool) {
            log.error("删除同声传译记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除同声传译记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除同声传译文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }

    /**
     * 根据用户id和记录id集合查询删除的信息
     *
     * @param userId
     * @param appId
     * @param delIdList
     * @return
     */
    @Override
    public List<CloudSimultaneousInterpretationDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return simultaneousInterpretationService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 校验同步的文件名称是否已存在
     * @param userId 用户ID
     * @param appId  appID
     * @param name   文件名
     * @return
     */
    @Override
    public boolean syncCheck(String userId, Long appId, String name) {
        //这里遵循索引最左匹配原则，使用 user_id 作为先决条件
        return simultaneousInterpretationService.count(Wrappers.<CloudSimultaneousInterpretation>lambdaQuery().eq(CloudSimultaneousInterpretation::getUserId, userId)
                .eq(CloudSimultaneousInterpretation::getAppId, appId).eq(CloudSimultaneousInterpretation::getName, name)) > 0;
    }

    /**
     * 修改同声传译表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = simultaneousInterpretationService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改同声传译表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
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
        return simultaneousInterpretationService.count(Wrappers.<CloudSimultaneousInterpretation>lambdaQuery().eq(CloudSimultaneousInterpretation::getId, id)
                .eq(CloudSimultaneousInterpretation::getUserId, userId).eq(CloudSimultaneousInterpretation::getAppId, appId)) > 0;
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
    public boolean checkRename(Long id, String userId, Long appId, String newName) {
        return simultaneousInterpretationService.count(Wrappers.<CloudSimultaneousInterpretation>lambdaQuery()
                .eq(CloudSimultaneousInterpretation::getUserId, userId).eq(CloudSimultaneousInterpretation::getAppId, appId)
                .eq(CloudSimultaneousInterpretation::getName, newName).ne(CloudSimultaneousInterpretation::getId, id)) > 0;
    }
}
