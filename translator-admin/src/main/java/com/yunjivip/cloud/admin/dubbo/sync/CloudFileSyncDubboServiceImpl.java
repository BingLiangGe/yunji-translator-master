package com.yunjivip.cloud.admin.dubbo.sync;

import com.yunjivip.cloud.admin.service.CloudFileSyncService;
import com.yunjivip.cloud.core.model.PageVo;
import com.yunjivip.cloud.core.model.Response;
import com.yunjivip.cloud.core.utils.EmptyUtils;
import com.yunjivip.cloud.dubbo.constants.CloudFileSyncConstant;
import com.yunjivip.cloud.dubbo.dto.CloudFileSyncPageDTO;
import com.yunjivip.cloud.dubbo.dto.UserCloudSyncsDTO;
import com.yunjivip.cloud.dubbo.service.CloudFileSyncDubboService;
import com.yunjivip.cloud.dubbo.vo.CloudFileSyncPageVO;
import com.yunjivip.cloud.dubbo.vo.UserCloudSyncInfoVO;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @Description: 网盘文件同步服务实现
 * @Author: PX
 * @Date: 2021/9/24 16:41
 */
@DubboService
public class CloudFileSyncDubboServiceImpl implements CloudFileSyncDubboService {
    @Autowired
    private CloudFileSyncService fileSyncService;

    /**
     * 网盘首页列表展示查询用户各模块同步情况
     * @param userCloudSyncsDTO
     * @return
     */
    @Override
    public Response<UserCloudSyncInfoVO> getUserCloudSyncs(UserCloudSyncsDTO userCloudSyncsDTO) {
//        Long voiceShorthandCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.VOICE_SHORTHAND);
//        Long transAsyncTaskCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.TRANS_ASYNC_TASK);
//        Long photoTransCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.PHOTO_TRANS);
        Long dialogueTranslateCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.DIALOGUE_TRANSLATE);
        Long textTranslationCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.TEXT_TRANSLATION);
//        Long simultaneousInterpretCount = fileSyncService.getSyncCountByModel(userCloudSyncsDTO, CloudFileSyncConstant.Model.SIMULTANEOUS_INTERPRETING);
        Long exportSyncCount = fileSyncService.getExportSyncCount(userCloudSyncsDTO, CloudFileSyncConstant.Type.EXPORT_SYNC);
        UserCloudSyncInfoVO userCloudSyncInfoVO = UserCloudSyncInfoVO.builder().userId(userCloudSyncsDTO.getUserId())
//                .voiceShorthandCount(voiceShorthandCount)
//                .transAsyncTaskCount(transAsyncTaskCount)
//                .photoTransCount(photoTransCount)
                .dialogueTranslateCount(dialogueTranslateCount)
                .textTranslationCount(textTranslationCount).exportSyncCount(exportSyncCount)
//                .simultaneousInterpretCount(simultaneousInterpretCount)
                .build();
        return Response.ok(userCloudSyncInfoVO);
    }

    /**
     * 分页查询用户网盘文件同步记录列表
     * @param fileSyncPageDTO
     * @return
     */
    @Override
    public Response<PageVo<CloudFileSyncPageVO>> getPageList(CloudFileSyncPageDTO fileSyncPageDTO) {
        if(EmptyUtils.isNotEmpty(fileSyncPageDTO.getFileType())) {
            fileSyncPageDTO.setModel(null);
            fileSyncPageDTO.setType(CloudFileSyncConstant.Type.EXPORT_SYNC);
        }
        PageVo<CloudFileSyncPageVO> pageVOList = fileSyncService.getPageList(fileSyncPageDTO);
        return Response.ok(pageVOList);
    }
}
