package com.yunjivip.cloud.admin.dubbo.devicescene;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunjivip.cloud.admin.mapper.devicescene.ApplicationSceneMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.DeviceSceneBannerMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.DeviceSceneMapMapper;
import com.yunjivip.cloud.admin.mapper.devicescene.DeviceSceneVideoMapper;
import com.yunjivip.cloud.admin.model.devicescene.ApplicationScene;
import com.yunjivip.cloud.admin.model.devicescene.DeviceSceneBanner;
import com.yunjivip.cloud.admin.model.devicescene.DeviceSceneMap;
import com.yunjivip.cloud.admin.model.devicescene.DeviceSceneVideo;
import com.yunjivip.cloud.dubbo.dto.DeviceResourceInfoDto;
import com.yunjivip.cloud.dubbo.service.quickphras.DeviceMediaDubboService;
import lombok.extern.slf4j.Slf4j;
import org.apache.dubbo.config.annotation.DubboService;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@DubboService
@Slf4j
public class DeviceMediaDubboServiceImpl implements DeviceMediaDubboService {

    @Resource
    private DeviceSceneMapMapper deviceSceneMapMapper;

    @Resource
    private ApplicationSceneMapper applicationSceneMapper;
    @Resource
    private DeviceSceneBannerMapper deviceSceneBannerMapper;
    @Resource
    private DeviceSceneVideoMapper deviceSceneVideoMapper;


    @Override
    public List<DeviceResourceInfoDto> getBannerListByDeviceTag(String deviceTag, Integer regionId) {
        log.info("【轮播图查询】开始 deviceTag={}, regionId={}", deviceTag, regionId);
        Long bannerSceneId = null;

        // 1. 查设备场景映射表，增加regionId过滤
        DeviceSceneMap map = deviceSceneMapMapper.selectOne(
                new LambdaQueryWrapper<DeviceSceneMap>()
                        .eq(DeviceSceneMap::getDeviceTag, deviceTag)
                        .eq(DeviceSceneMap::getRegionId, regionId)
        );
        if (map != null && map.getBannerSceneId() != null) {
            bannerSceneId = map.getBannerSceneId();
            log.info("【轮播图查询】映射表找到 bannerSceneId={}", bannerSceneId);
        } else {
            // 2. 查默认场景（is_default=1, regionId），注意这里也需要regionId过滤
            ApplicationScene defaultScene = applicationSceneMapper.selectOne(
                    new LambdaQueryWrapper<ApplicationScene>()
                            .eq(ApplicationScene::getIsDefault, 1)
                            .eq(ApplicationScene::getRegionId, regionId)
            );
            if (defaultScene != null && defaultScene.getId() != null) {
                bannerSceneId = defaultScene.getId();
                log.info("【轮播图查询】未找到映射，使用默认场景 bannerSceneId={}", bannerSceneId);
            } else {
                log.warn("【轮播图查询】未找到设备映射和默认场景，返回空");
                return Collections.emptyList();
            }
        }

        // 3. 查轮播图表，增加regionId过滤
        DeviceSceneBanner banner = deviceSceneBannerMapper.selectOne(
                new LambdaQueryWrapper<DeviceSceneBanner>()
                        .eq(DeviceSceneBanner::getSceneId, bannerSceneId)
                        .eq(DeviceSceneBanner::getRegionId, regionId)
                        .eq(DeviceSceneBanner::getStatus, 1)
        );
        if (banner == null || banner.getImageUrls() == null || banner.getImageUrls().isEmpty()) {
            log.info("【轮播图查询】无可用轮播图，sceneId={}", bannerSceneId);
            return Collections.emptyList();
        }

        String title = banner.getTitle();
        String[] urls = banner.getImageUrls().split(",");
        List<DeviceResourceInfoDto> result = Arrays.stream(urls)
                .map(String::trim)
                .filter(url -> !url.isEmpty())
                .map(url -> new DeviceResourceInfoDto(title, url))
                .collect(Collectors.toList());

        log.info("【轮播图查询】完成，deviceTag={}, regionId={}, 返回{}条数据", deviceTag, regionId, result.size());
        return result;
    }

    @Override
    public List<DeviceResourceInfoDto> getVideoListByDeviceTag(String deviceTag, Integer regionId) {
        log.info("【视频查询】开始 deviceTag={}, regionId={}", deviceTag, regionId);
        Long videoSceneId = null;

        // 1. 查设备场景映射表，增加regionId过滤
        DeviceSceneMap map = deviceSceneMapMapper.selectOne(
                new LambdaQueryWrapper<DeviceSceneMap>()
                        .eq(DeviceSceneMap::getDeviceTag, deviceTag)
                        .eq(DeviceSceneMap::getRegionId, regionId)
        );
        if (map != null && map.getVideoSceneId() != null) {
            videoSceneId = map.getVideoSceneId();
            log.info("【视频查询】映射表找到 videoSceneId={}", videoSceneId);
        } else {
            // 2. 查默认场景（is_default=1, regionId），注意这里也需要regionId过滤
            ApplicationScene defaultScene = applicationSceneMapper.selectOne(
                    new LambdaQueryWrapper<ApplicationScene>()
                            .eq(ApplicationScene::getIsDefault, 1)
                            .eq(ApplicationScene::getRegionId, regionId)
            );
            if (defaultScene != null && defaultScene.getId() != null) {
                videoSceneId = defaultScene.getId();
                log.info("【视频查询】未找到映射，使用默认场景 videoSceneId={}", videoSceneId);
            } else {
                log.info("【视频查询】未找到设备映射和默认场景，返回空");
                return Collections.emptyList();
            }
        }

        // 3. 查视频表，增加regionId过滤
        DeviceSceneVideo video = deviceSceneVideoMapper.selectOne(
                new LambdaQueryWrapper<DeviceSceneVideo>()
                        .eq(DeviceSceneVideo::getSceneId, videoSceneId)
                        .eq(DeviceSceneVideo::getRegionId, regionId)
                        .eq(DeviceSceneVideo::getStatus, 1)
        );
        if (video == null || video.getVideoUrls() == null || video.getVideoUrls().isEmpty()) {
            log.info("【视频查询】无可用视频，sceneId={}", videoSceneId);
            return Collections.emptyList();
        }

        String title = video.getTitle();
        String[] urls = video.getVideoUrls().split(",");
        List<DeviceResourceInfoDto> result = Arrays.stream(urls)
                .map(String::trim)
                .filter(url -> !url.isEmpty())
                .map(url -> new DeviceResourceInfoDto(title, url))
                .collect(Collectors.toList());

        log.info("【视频查询】完成，deviceTag={}, regionId={}, 返回{}条数据", deviceTag, regionId, result.size());
        return result;
    }

}
