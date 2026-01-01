package com.yunjivip.cloud.admin.dubbo.sync;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yunjivip.cloud.admin.model.sync.CloudTransFileSync;
import com.yunjivip.cloud.admin.model.user.CloudUser;
import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.admin.service.CloudTransFileSyncService;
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
import com.yunjivip.cloud.dubbo.service.CloudTransFileSyncDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncDelVO;
import com.yunjivip.cloud.dubbo.vo.CloudTransFileSyncPageVO;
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
 * @author snh
 * @description: 导出翻译文件同步网盘服务实现
 * @date 2021/8/25
 */
@Slf4j
@DubboService
public class CloudTransFileSyncDubboServiceImpl implements CloudTransFileSyncDubboService {
    @Autowired
    private CloudTransFileSyncService cloudTransFileSyncService;
    @Autowired
    private CloudUserCapacityService userCapacityService;
    @Autowired
    private TransDeviceService transDeviceService;
    @Autowired
    private CloudFileSyncService fileSyncService;
    @Autowired
    private CloudUserService cloudUserService;

    /**
     * 分页查询指定各模块中同步文件记录列表
     * @param transFileSyncPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudTransFileSyncPageVO>> page(CloudTransFileSyncPageDTO transFileSyncPageDTO) {
        LambdaQueryWrapper<CloudTransFileSync> sql=new LambdaQueryWrapper<>();
        sql.eq(CloudTransFileSync::getModel,transFileSyncPageDTO.getModel()).eq(CloudTransFileSync::getUserId,transFileSyncPageDTO.getUserId())
                .eq(CloudTransFileSync::getAppId,transFileSyncPageDTO.getAppId());
        if (EmptyUtils.isNotEmpty(transFileSyncPageDTO.getFileType())) {
            sql.eq(CloudTransFileSync::getFileType, transFileSyncPageDTO.getFileType());
        }
        if(StringUtils.isNotBlank(transFileSyncPageDTO.getKeyword())){
            sql.like(CloudTransFileSync::getName,transFileSyncPageDTO.getKeyword());
        }
        switch (transFileSyncPageDTO.getSortType()){
            case 1:
                if("asc".equals(transFileSyncPageDTO.getSortRule())){
                    sql.orderByAsc(CloudTransFileSync::getAddTime);
                }else{
                    sql.orderByDesc(CloudTransFileSync::getAddTime);
                }
                break;
            case 2:
                if("asc".equals(transFileSyncPageDTO.getSortRule())){
                    sql.orderByAsc(CloudTransFileSync::getFileSize);
                }else{
                   sql.orderByDesc(CloudTransFileSync::getFileSize);
                }
                break;
            default:
                sql.orderByAsc(CloudTransFileSync::getAddTime);
        }
        IPage<CloudTransFileSyncPageVO> page= cloudTransFileSyncService.page(new Page<>(transFileSyncPageDTO.getPage(),transFileSyncPageDTO.getPageSize()),sql)
                .convert(record ->{
                    CloudTransFileSyncPageVO vo = new CloudTransFileSyncPageVO();
                    BeanUtils.copyProperties(record,vo);
                    return vo;
                });
        PageVo<CloudTransFileSyncPageVO> pageVo=new PageVo<>();
        pageVo.setPage(page.getCurrent());
        pageVo.setPageSize(page.getPages());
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
    public boolean syncCheck(Integer model, String userId, Long appId, String name) {
        return cloudTransFileSyncService.count(Wrappers.<CloudTransFileSync>lambdaQuery().eq(CloudTransFileSync::getModel, model)
                .eq(CloudTransFileSync::getUserId, userId).eq(CloudTransFileSync::getAppId, appId).eq(CloudTransFileSync::getName, name)) > 0;
    }

    /**
     * 各个模块导出翻译文件同步的通用接口
     * @param transFileSyncDTO
     * @return
     */
    @Override
    public FileSyncReturnVO sync(CloudTransFileSyncDTO transFileSyncDTO) {
        String userId = transFileSyncDTO.getUserId();
        String name = transFileSyncDTO.getName();
        Long fileSize = transFileSyncDTO.getFileSize();
        Long appId = transFileSyncDTO.getAppId();
        String deviceTag = transFileSyncDTO.getDeviceTag();
        CloudTransFileSync transFileSync = CloudTransFileSync.builder().id(SnowFlake.nextId())
                .model(transFileSyncDTO.getModel()).name(name).fileUrl(transFileSyncDTO.getFileUrl())
                .format(transFileSyncDTO.getFormat()).fromId(transFileSyncDTO.getFromId())
                .toId(transFileSyncDTO.getToId()).fileType(transFileSyncDTO.getFileType())
                .fileSize(fileSize).createTime(transFileSyncDTO.getCreateTime()).addTime(LocalDateTime.now())
                .userId(userId).appName(transFileSyncDTO.getAppName()).appId(appId).deviceTag(deviceTag)
                .spare(transFileSyncDTO.getSpare()).attach(transFileSyncDTO.getAttach()).build();
        if (StringUtils.isNotBlank(deviceTag) && !userId.equals(deviceTag)) {
            CloudUser cloudUser = cloudUserService.getOne(Wrappers.<CloudUser>lambdaQuery().eq(CloudUser::getUsername, deviceTag));
            if(EmptyUtils.isEmpty(cloudUser)) {
                TransDeviceVO transDeviceVO = transDeviceService.getDeviceInfoByTag(deviceTag);
                if (EmptyUtils.isEmpty(transDeviceVO)) {
                    log.error("用户id：{}，同步设备: {}, 导出翻译文件：{}，数据失败", userId, deviceTag, name);
                    throw new RuntimeException("设备信息不存在");
                }
                transFileSync.setDeviceType(transDeviceVO.getDeviceType());
            }
        }
        Boolean result = cloudTransFileSyncService.save(transFileSync);
        if (!result) {
            log.error("用户id：{}，同步导出翻译文件：{}，数据失败", userId, name);
            throw new RuntimeException("同步导出翻译文件失败");
        }
        result = userCapacityService.deductUserCapacity(userId, appId, fileSize);
        if (!result) {
            log.error("同步导出翻译文件后修改用户id：{}，可用网盘容量扣除{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        // 保存网盘文件同步记录
        CloudFileSyncAddDTO fileSyncAddDTO = CloudFileSyncAddDTO.builder().id(SnowFlake.nextId())
                .model(transFileSyncDTO.getModel()).type(CloudFileSyncConstant.Type.EXPORT_SYNC)
                .name(name).fileUrl(transFileSyncDTO.getFileUrl()).format(transFileSyncDTO.getFormat())
                .fromLangId(transFileSyncDTO.getFromId()).toLangId(transFileSyncDTO.getToId())
                .fileType(transFileSyncDTO.getFileType()).createTime(transFileSyncDTO.getCreateTime())
                .fileSize(fileSize).userId(userId).appId(appId).appName(transFileSyncDTO.getAppName())
                .deviceType(transFileSync.getDeviceType()).spare(transFileSyncDTO.getSpare())
                .deviceTag(deviceTag).attach(transFileSyncDTO.getAttach()).build();
        result = fileSyncService.saveSyncRecord(fileSyncAddDTO);
        if (!result) {
            log.error("同步导出翻译文件后保存用户id：{}，appId：{}, 的网盘文件同步记录，失败", userId, appId);
            throw new RuntimeException("保存网盘文件同步记录失败");
        }
        FileSyncReturnVO fileSyncReturnVO = FileSyncReturnVO.builder().result(result).id(transFileSync.getId())
                .syncId(fileSyncAddDTO.getId()).build();
        return fileSyncReturnVO;
    }

    /**
     * 修改导出翻译文件同步表中的网盘同步记录id
     * @param syncId
     * @param id
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> updateSyncId(Long syncId, Long id) {
        boolean result = cloudTransFileSyncService.updateSyncId(syncId, id);
        if (!result) {
            log.error("修改导出翻译文件同步表中记录id：{}, 的网盘同步记录id：{}, 失败", id, syncId);
        }
        return Response.ok(result);
    }

    /**
     * 查询用户的模块同步记录是否存在
     * @param id
     * @param userId
     * @param appId
     * @return
     */
    @Override
    public Integer getModelById(Long id, String userId, Long appId) {
        return cloudTransFileSyncService.getModelById(id, userId, appId);
    }

    /**
     * 校验修改的文件名称是否已存在
     * @param id
     * @param model
     * @param userId
     * @param appId
     * @param newName
     * @return
     */
    @Override
    public boolean checkRename(Long id, Integer model, String userId, Long appId, String newName) {
        return cloudTransFileSyncService.count(Wrappers.<CloudTransFileSync>lambdaQuery().eq(CloudTransFileSync::getModel, model)
                .eq(CloudTransFileSync::getUserId, userId).eq(CloudTransFileSync::getAppId, appId).eq(CloudTransFileSync::getName, newName)
                .ne(CloudTransFileSync::getId, id)) > 0;
    }

    /**
     * 修改导出翻译同步记录文件名
     * @param syncRecordRenameDTO
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Response<Boolean> rename(CloudSyncRecordRenameDTO syncRecordRenameDTO) {
        Long id = syncRecordRenameDTO.getId();
        String newName = syncRecordRenameDTO.getNewName();
        CloudTransFileSync transFileSync = CloudTransFileSync.builder().id(id)
                .name(newName).updateTime(LocalDateTime.now()).build();
        boolean result = cloudTransFileSyncService.updateById(transFileSync);
        if (!result) {
            log.error("修改导出翻译同步记录id：{}, 文件名改为：{}，失败", id, newName);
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
    public List<CloudTransFileSyncDelVO> getListByUIdAndIds(String userId, Long appId, List<Long> delIdList) {
        return cloudTransFileSyncService.getListByUIdAndIds(userId, appId, delIdList);
    }

    /**
     * 删除/批量删除导出翻译文件同步记录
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
        List<Long> syncIdList = cloudTransFileSyncService.getSyncIdsByIds(userId, appId, delIdList);
        boolean rmBool = cloudTransFileSyncService.remove(Wrappers.<CloudTransFileSync>lambdaQuery().eq(CloudTransFileSync::getUserId, userId)
                .eq(CloudTransFileSync::getAppId, appId).in(CloudTransFileSync::getId, delIdList));
        if (!rmBool) {
            log.error("删除导出翻译文件同步记录id为：{}, 失败", JSON.toJSONString(delIdList));
            throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
        }
        // 批量删除网盘文件同步表的记录
        if(EmptyUtils.isNotEmpty(syncIdList)){
            rmBool = fileSyncService.batchRemoveList(syncIdList);
            if (!rmBool) {
                log.error("删除导出翻译文件同步记录id为：{}, 后删除关联的网盘文件同步表id：{}, 失败", JSON.toJSONString(delIdList), JSON.toJSONString(syncIdList));
                throw new BusinessException(ResponseStatus.INTERNAL_SERVER_ERROR);
            }
        }
        // 删除成功后要加用户的可用网盘容量
        rmBool = userCapacityService.addUserCapacity(userId, appId, fileSize);
        if (!rmBool) {
            log.error("删除导出翻译文件后修改用户id：{}，可用网盘容量增加{}，失败", userId, fileSize);
            throw new RuntimeException("修改用户可用网盘容量失败");
        }
        return rmBool;
    }
}
