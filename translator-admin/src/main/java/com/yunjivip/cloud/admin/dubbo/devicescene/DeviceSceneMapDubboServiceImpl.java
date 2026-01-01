package com.yunjivip.cloud.admin.dubbo.devicescene;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunjivip.cloud.admin.mapper.devicescene.*;
import com.yunjivip.cloud.admin.model.devicescene.*;
import com.yunjivip.cloud.dubbo.dto.*;
import com.yunjivip.cloud.dubbo.service.quickphras.DeviceSceneMapDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.BeanUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 设备场景资源 Dubbo 实现
 * 提供根据设备标签查询资源的服务实现
 */
@DubboService
@Slf4j
public class DeviceSceneMapDubboServiceImpl implements DeviceSceneMapDubboService {

    @Resource
    private DeviceSceneMapMapper deviceSceneMapMapper;
    @Resource
    private QuickPhraseMapper quickPhraseMapper;
    @Resource
    private QuickPhraseLineMapper quickPhraseLineMapper;
    @Resource
    private DeviceSceneVideoMapper deviceSceneVideoMapper;
    @Resource
    private DeviceSceneBannerMapper deviceSceneBannerMapper;
    @Resource
    private ApplicationSceneMapper applicationSceneMapper;

    /**
     * 根据设备标签查询设备相关的资源数据
     *
     * @param deviceTag 设备标签
     * @return 设备资源数据传输对象
     */
    @Override
    public DeviceResourceDTO queryResourceByDeviceTag(String deviceTag) {
        log.info("[设备资源查询] deviceTag={}", deviceTag);

        // 1. 查映射表
        LambdaQueryWrapper<DeviceSceneMap> mapQuery = new LambdaQueryWrapper<>();
        mapQuery.eq(DeviceSceneMap::getDeviceTag, deviceTag);
        DeviceSceneMap deviceSceneMap = deviceSceneMapMapper.selectOne(mapQuery);
        if (deviceSceneMap == null) {
            log.warn("[设备资源查询] 未找到设备映射 deviceTag={}", deviceTag);
            throw new RuntimeException("设备不存在或未配置映射关系");
        }
        log.info("[设备资源查询] 查询到映射: {}", deviceSceneMap);

        // 2. 查询场景名称Map
        List<Long> sceneIds = Arrays.asList(
                deviceSceneMap.getQuickSceneId(),
                deviceSceneMap.getVideoSceneId(),
                deviceSceneMap.getBannerSceneId()
        );
        List<ApplicationScene> sceneList = applicationSceneMapper.selectBatchIds(sceneIds);
        Map<Long, String> sceneNameMap = sceneList.stream()
                .collect(Collectors.toMap(ApplicationScene::getId, ApplicationScene::getSceneName));

        // 3. 查快捷语
        LambdaQueryWrapper<QuickPhrase> qpQuery = new LambdaQueryWrapper<>();
        qpQuery.eq(QuickPhrase::getSceneId, deviceSceneMap.getQuickSceneId());
        List<QuickPhrase> quickPhraseList = quickPhraseMapper.selectList(qpQuery);

        List<QuickPhraseDTO> quickPhraseDTOList = new ArrayList<>();
        for (QuickPhrase qp : quickPhraseList) {
            QuickPhraseDTO qdto = new QuickPhraseDTO();
            qdto.setSceneId(qp.getSceneId());
            qdto.setSceneName(sceneNameMap.get(qp.getSceneId()));
            qdto.setStatus(qp.getStatus());

            // 查内容行，只返回内容数组
            LambdaQueryWrapper<QuickPhraseLine> lineQuery = new LambdaQueryWrapper<>();
            lineQuery.eq(QuickPhraseLine::getPhraseId, qp.getId());
            List<QuickPhraseLine> lines = quickPhraseLineMapper.selectList(lineQuery);
            List<String> contentList = lines.stream()
                    .map(QuickPhraseLine::getContent)
                    .collect(Collectors.toList());
            qdto.setContent(contentList);

            quickPhraseDTOList.add(qdto);
        }
        log.info("[设备资源查询] 快捷语数量: {}", quickPhraseDTOList.size());

        // 4. 查视频
        LambdaQueryWrapper<DeviceSceneVideo> videoQuery = new LambdaQueryWrapper<>();
        videoQuery.eq(DeviceSceneVideo::getSceneId, deviceSceneMap.getVideoSceneId());
        List<DeviceSceneVideo> videoList = deviceSceneVideoMapper.selectList(videoQuery);
        List<DeviceSceneVideoDTO> videoDTOList = videoList.stream().map(v -> {
            DeviceSceneVideoDTO vdto = new DeviceSceneVideoDTO();
            BeanUtils.copyProperties(v, vdto);
            vdto.setSceneName(sceneNameMap.get(v.getSceneId()));
            vdto.setVideoUrls(
                    Arrays.stream(v.getVideoUrls().split(","))
                            .map(String::trim).collect(Collectors.toList())
            );
            return vdto;
        }).collect(Collectors.toList());
        log.info("[设备资源查询] 视频数量: {}", videoDTOList.size());

        // 5. 查轮播图
        LambdaQueryWrapper<DeviceSceneBanner> bannerQuery = new LambdaQueryWrapper<>();
        bannerQuery.eq(DeviceSceneBanner::getSceneId, deviceSceneMap.getBannerSceneId());
        List<DeviceSceneBanner> bannerList = deviceSceneBannerMapper.selectList(bannerQuery);
        List<DeviceSceneBannerDTO> bannerDTOList = bannerList.stream().map(b -> {
            DeviceSceneBannerDTO bdto = new DeviceSceneBannerDTO();
            BeanUtils.copyProperties(b, bdto);
            bdto.setSceneName(sceneNameMap.get(b.getSceneId()));
            bdto.setImageUrls(
                    Arrays.stream(b.getImageUrls().split(","))
                            .map(String::trim).collect(Collectors.toList())
            );
            return bdto;
        }).collect(Collectors.toList());
        log.info("[设备资源查询] 轮播图数量: {}", bannerDTOList.size());

        // 6. 封装DTO
        DeviceResourceDTO resourceDTO = new DeviceResourceDTO();
        resourceDTO.setDeviceTag(deviceTag);
        resourceDTO.setQuickPhrases(quickPhraseDTOList);
        resourceDTO.setVideos(videoDTOList);
        resourceDTO.setBanners(bannerDTOList);

        log.info("[设备资源查询] 封装返回成功 deviceTag={}", deviceTag);

        return resourceDTO;
    }
}
